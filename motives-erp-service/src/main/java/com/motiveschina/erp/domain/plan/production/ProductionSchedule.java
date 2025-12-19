package com.motiveschina.erp.domain.plan.production;

import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;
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
     * 销售订单ID
     */
    @Column(name = "sales_order_id", nullable = false)
    private Long salesOrderId;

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

    /**
     * 交期
     */
    @Column(name = "delivery_date")
    private LocalDate deliveryDate;

    /**
     * 主面料到场日
     */
    @Column(name = "fabric_arrival_date")
    private LocalDate fabricArrivalDate;

    /**
     * 加工单价
     */
    @Column(name = "unit_price", precision = 18, scale = 8)
    private BigDecimal unitPrice;

    /**
     * 单价币种
     */
    @Column(name = "currency", length = 20)
    private String currency;

    /**
     * 总成本
     */
    @Column(name = "total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount;

    /**
     * 合同ID
     */
    @Column(name = "contract_id")
    private Long contractId;

    /**
     * 合同编号
     */
    @Column(name = "contract_no", length = 50)
    private String contractNo;

    /**
     * 是否已签合同
     */
    @Column(name = "contracted", nullable = false)
    private Boolean contracted = false;

    public ProductionSchedule setItems(List<ProductionScheduleItem> items) {
        this.items.clear();
        this.items.addAll(items);
        this.items.forEach(item -> item.setSchedule(this));
        this.tidy();
        return this;
    }

    public void submit() {
        this.status = ProductionScheduleStatus.SUBMITTED;
    }

    public void cancel() {
        this.status = ProductionScheduleStatus.CANCELLED;
    }

    public boolean isEffective() {
        return this.status == ProductionScheduleStatus.SUBMITTED;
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

    public ProductionSchedule withPlan(ProductionPlan plan) {
        this.plan = plan;
        if (plan != null) {
            this.salesOrderId = plan.getSalesOrderId();
        }
        return this;
    }

    public ProductionSchedule withFactory(Factory factory) {
        this.factory = factory;
        return this;
    }

    public ProductionSchedule withTimeLimitation(LocalDate deliveryDate, LocalDate fabricArrivalDate) {
        this.deliveryDate = deliveryDate;
        this.fabricArrivalDate = fabricArrivalDate;
        return this;
    }

    public ProductionSchedule withUnitPrice(BigDecimal unitPrice, String currency) {
        this.unitPrice = unitPrice;
        this.currency = currency;
        this.tidy();
        return this;
    }

    public void signContract(Long contractId, String contractNo) {
        this.contractId = contractId;
        this.contractNo = contractNo;
        this.contracted = true;
        this.status = ProductionScheduleStatus.EFFECTIVE;
    }

    public void releaseContract() {
        if (this.contracted) {
            this.status = ProductionScheduleStatus.SUBMITTED;
        }
        this.contractId = null;
        this.contractNo = null;
        this.contracted = false;
    }

    private void tidy() {
        this.quantity = this.items.stream()
            .mapToInt(ProductionScheduleItem::getQuantity)
            .sum();
        if (this.unitPrice == null || this.quantity == 0) {
            this.totalAmount = BigDecimal.ZERO;
            return;
        }
        this.totalAmount = this.unitPrice.multiply(BigDecimal.valueOf(this.quantity))
            .setScale(DomainConstants.DECIMAL_SCALE, java.math.RoundingMode.HALF_UP);
    }

}
