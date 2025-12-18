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
@Table(name = "production_schedule_item")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class ProductionScheduleItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 生产计划
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_item_id", nullable = false)
    private ProductionPlanItem planItem;

    /**
     * 排产
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "schedule_id")
    private ProductionSchedule schedule;

    /**
     * 订单明细ID
     */
    @Column(name = "sales_order_item_id", nullable = false)
    private Long salesOrderItemId;

    /**
     * 排产数量
     */
    @Column(name = "schedule_qty", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private Integer quantity = 0;

    public ProductionScheduleItem forPlanItem(ProductionPlanItem planItem) {
        this.planItem = planItem;
        this.salesOrderItemId = planItem.getSalesOrderItemId();
        return this;
    }

    public ProductionScheduleItem withQuantity(Integer quantity) {
        this.quantity = quantity != null ? quantity : 0;
        return this;
    }

}
