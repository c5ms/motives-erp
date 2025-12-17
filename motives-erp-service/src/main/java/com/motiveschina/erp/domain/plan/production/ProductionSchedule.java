package com.motiveschina.erp.domain.plan.production;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

/**
 * 排产记录
 * <p>
 * 记录排产信息，涵盖排产来源，同步记录排产数量等信息，形成 "需求 - 排产 - 闭环" 的管理记录。
 */
@Entity
@Table(name = "production_schedule")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class ProductionSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 生产需求
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_item_id", nullable = false)
    private ProductionRequirement requirement;

    /**
     * 排产类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20)
    private ProductionScheduleType type;

    /**
     * 加工单ID
     */
    @Column(name = "production_order_id")
    private Long productionOrderId;

    /**
     * 加工单项ID
     */
    @Column(name = "production_order_item_id")
    private Long productionOrderItemId;

    /**
     * 加工明细ID
     */
    @Column(name = "production_order_detail_id")
    private Long productionOrderDetailId;

    /**
     * 成衣采购单ID
     */
    @Column(name = "garment_purchase_order_id")
    private Long garmentPurchaseOrderId;

    /**
     * 排产数量
     */
    @Column(name = "schedule_qty", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal quantity = BigDecimal.ZERO;

    /**
     * 通过加工单创建排产记录
     *
     * @param requirement             生产需求
     * @param productionOrderId       加工单ID
     * @param productionOrderItemId  加工单项ID
     * @param productionOrderDetailId 加工明细ID
     * @param quantity               排产数量
     */
    public static ProductionSchedule productionOrder(ProductionRequirement requirement,
                                                      Long productionOrderId,
                                                      Long productionOrderItemId,
                                                      Long productionOrderDetailId,
                                                      BigDecimal quantity) {
        if (productionOrderId == null || productionOrderItemId == null || productionOrderDetailId == null) {
            throw new IllegalArgumentException("加工单ID、加工单项ID、加工明细ID不能为空");
        }
        if (quantity == null || quantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("排产数量不能小于等于0");
        }
        var schedule = new ProductionSchedule();
        schedule.requirement = requirement;
        schedule.type = ProductionScheduleType.PRODUCTION_ORDER;
        schedule.productionOrderId = productionOrderId;
        schedule.productionOrderItemId = productionOrderItemId;
        schedule.productionOrderDetailId = productionOrderDetailId;
        schedule.quantity = quantity;
        return schedule;
    }

    /**
     * 通过成衣采购单创建排产记录
     *
     * @param requirement           生产需求
     * @param garmentPurchaseOrderId 成衣采购单ID
     * @param quantity             排产数量
     */
    public static ProductionSchedule garmentPurchase(ProductionRequirement requirement,
                                                     Long garmentPurchaseOrderId,
                                                     BigDecimal quantity) {
        if (garmentPurchaseOrderId == null) {
            throw new IllegalArgumentException("成衣采购单ID不能为空");
        }
        if (quantity == null || quantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("排产数量不能小于等于0");
        }
        var schedule = new ProductionSchedule();
        schedule.requirement = requirement;
        schedule.type = ProductionScheduleType.GARMENT_PURCHASE;
        schedule.garmentPurchaseOrderId = garmentPurchaseOrderId;
        schedule.quantity = quantity;
        return schedule;
    }
}
