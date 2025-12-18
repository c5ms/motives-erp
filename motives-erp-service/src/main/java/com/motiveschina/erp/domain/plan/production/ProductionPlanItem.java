package com.motiveschina.erp.domain.plan.production;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.util.ArrayList;
import java.util.List;

/**
 * 生产需求
 * <p>
 * SKU级别的生产需求，每个需求对应一个SKU（款式-颜色-尺码+数量）。
 * 跟踪该需求的排产进度和生产进度。
 */
@Entity
@Table(name = "production_requirement")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class ProductionPlanItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 主生产计划
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id", nullable = false)
    private ProductionPlan plan;

    /**
     * 需求类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20)
    private ProductionPlanItemType type;

    /**
     * 进度跟踪
     */
    private ProductionQuantity quantity = ProductionQuantity.empty();


    /**
     * 订单明细ID
     */
    @Column(name = "sales_order_item_id", nullable = false)
    private Long salesOrderItemId;

    public static ProductionPlanItem of(ProductionPlanItemType type, Integer quantity) {
        var item = new ProductionPlanItem();
        item.type = type;
        item.quantity = ProductionQuantity.ofDemand(quantity);
        return item;
    }

    public String key() {
        return String.format("%s", getSalesOrderItemId());
    }

    public ProductionPlanItem forSalesOrder(Long orderItemId) {
        this.salesOrderItemId = orderItemId;
        return this;
    }

    public boolean isPendingAll() {
        return this.quantity.getScheduled() == 0 && this.quantity.getProduced() == 0;
    }

    public boolean isActive() {
        return this.quantity.getPending() > 0 || this.quantity.getScheduled() > 0 || this.quantity.getProduced() > 0;
    }

    public void updateFrom(ProductionPlanItem newItem) {
        var newDemandQty = newItem.getQuantity().getPending() + newItem.getQuantity().getScheduled() + newItem.getQuantity().getProduced();
        var oldScheduled = this.quantity.getScheduled();
        var oldProduced = this.quantity.getProduced();

        var newPendingQty = newDemandQty - oldScheduled - oldProduced;
        if (newPendingQty < 0) {
            newPendingQty = 0;
        }

        this.quantity = ProductionQuantity.of(newPendingQty, oldScheduled, oldProduced);
    }

}
