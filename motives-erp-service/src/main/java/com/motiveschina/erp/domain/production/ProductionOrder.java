package com.motiveschina.erp.domain.production;

import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.domain.shared.no.NoJpaConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 加工单
 * <p>
 * 用于处理加工业务，将生产计划中的生产需求转化为具体的加工任务。
 * 加工单创建后为草稿状态，提交后生效。
 */
@Entity
@Table(name = "production_order")
@Getter
@Setter
@FieldNameConstants
public class ProductionOrder extends AbstractDomainRoot {
    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "加工单状态无效");

    /**
     * 编号
     */
    @Convert(converter = NoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private No no;

    /**
     * 加工厂
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id", nullable = false)
    private Factory factory;

    /**
     * 加工模式
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "production_mode", nullable = false, length = 20)
    private ProductionMode productionMode;

    /**
     * 加工单类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20)
    private ProductionOrderType type = ProductionOrderType.SALES_ORDER;

    /**
     * 交期
     */
    @Column(name = "delivery_date")
    private LocalDate deliveryDate;

    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;

    /**
     * 状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ProductionOrderStatus status = ProductionOrderStatus.DRAFT;

    /**
     * 加工项
     */
    @OneToMany(mappedBy = "productionOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductionOrderItem> items = new ArrayList<>();

    /**
     * 加工费用
     */
    @Embedded
    private ProductionOrderFee fee = ProductionOrderFee.empty();

    /**
     * 加工合同
     */
    @OneToOne(mappedBy = "productionOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private ProductionOrderContract contract;

    /**
     * 提交加工单
     * <p>
     * 将草稿状态的加工单提交，提交后生效。
     */
    public void submit() {
        AssertionUtils.must(this.status == ProductionOrderStatus.DRAFT, INVALID_STATUS);
        this.status = ProductionOrderStatus.SUBMITTED;
    }

    /**
     * 根据生产计划创建加工项
     * <p>
     * 根据生产计划及其包含的生产需求，初始化加工项和加工明细。
     *
     * @param plan 生产计划
     * @return 创建的加工项
     */
    public ProductionOrderItem addItemFromPlan(com.motiveschina.erp.domain.plan.production.ProductionPlan plan) {
        var item = new ProductionOrderItem();
        item.setProductionOrder(this);
        item.setProductionPlanId(plan.getId());
        item.setSalesOrderId(plan.getSalesOrderId());

        for (var requirement : plan.getItems()) {
            var schedulePending = requirement.getProgress().getSchedulePending();
            if (schedulePending == null || schedulePending <= 0) {
                continue;
            }
            var detail = new ProductionOrderDetail();
            detail.setProductionOrderItem(item);
            detail.setProductionRequirementId(requirement.getId());
            detail.setSalesOrderId(plan.getSalesOrderId());
            detail.setSalesOrderItemId(requirement.getSalesOrderItemId());
            detail.setQuantity(java.math.BigDecimal.valueOf(schedulePending));
            item.getDetails().add(detail);
        }

        this.items.add(item);
        return item;
    }

}
