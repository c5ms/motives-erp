package com.motiveschina.erp.domain.plan.production;

import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;


@Entity
@Table(name = "production_schedule")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class ProductionSchedule {
    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "无效的状态");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 生产需求
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id", nullable = false)
    private ProductionPlan plan;

    /**
     * 排产工厂
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id", nullable = false)
    private Factory factory;

    /**
     * 总排产数量
     */
    @Column(name = "schedule_qty", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private Integer quantity = 0;

    /**
     * 排产明细
     */
    @OneToMany(mappedBy = "schedule", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductionScheduleItem> items = new ArrayList<>();

    /**
     * 排产状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ProductionScheduleStatus status = ProductionScheduleStatus.DRAFT;


    public ProductionSchedule setItems(List<ProductionScheduleItem> items) {
        this.items.clear();
        this.items.addAll(items);
        this.items.forEach(item -> item.setSchedule(this));
        this.quantity = this.items.stream()
            .mapToInt(ProductionScheduleItem::getQuantity)
            .sum();
        return this;
    }

    public void submit() {
        AssertionUtils.must(this.status == ProductionScheduleStatus.DRAFT, INVALID_STATUS);
        AssertionUtils.must(this.items != null && !this.items.isEmpty(), SimpleErrorCode.of("NO_SCHEDULE_ITEMS", "排产记录没有明细，无法提交"));
        this.status = ProductionScheduleStatus.EFFECTIVE;
    }

    public void cancel() {
        AssertionUtils.must(this.status == ProductionScheduleStatus.EFFECTIVE, INVALID_STATUS);
        this.status = ProductionScheduleStatus.CANCELLED;
    }

    public boolean isEffective(){
        return this.status == ProductionScheduleStatus.EFFECTIVE;
    }

    public Optional<ProductionScheduleItem> findItem(Long itemId) {
        return this.items.stream()
            .filter(item -> Objects.equals(item.getId(), itemId))
            .findFirst();
    }

    public ProductionScheduleItem createNewItem() {
        var item = new ProductionScheduleItem();
        item.setSchedule(this);
        this.items.add(item);
        return item;
    }

    public ProductionSchedule forPlan(ProductionPlan plan) {
        this.plan = plan;
        return this;
    }

    public ProductionSchedule forFactory(Factory factory) {
        this.factory = factory;
        return this;
    }

}
