package com.motiveschina.erp.domain.plan.delivery;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Entity
@Table(name = "delivery_plan_item")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class DeliveryPlanItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id", nullable = false)
    private DeliveryPlan plan;

    @Embedded
    private DeliveryQuantity quantity = DeliveryQuantity.empty();

    @Column(name = "sales_order_item_id", nullable = false)
    private Long salesOrderItemId;

    public static DeliveryPlanItem of(BigDecimal demandQty) {
        var item = new DeliveryPlanItem();
        item.quantity = DeliveryQuantity.ofDemand(demandQty);
        return item;
    }

    public String key() {
        return String.valueOf(getSalesOrderItemId());
    }

    public DeliveryPlanItem forSalesOrder(Long orderItemId) {
        this.salesOrderItemId = orderItemId;
        return this;
    }

    public boolean isPendingAll() {
        return this.quantity.isPendingAll();
    }

    public boolean isActive() {
        return !this.quantity.isEmpty();
    }

    public void updateFrom(DeliveryPlanItem newItem) {
        var newDemandQty = newItem.getQuantity().getDemandQty();
        var oldShipped = this.quantity.getShippedQty();
        this.quantity = DeliveryQuantity.ofDemand(newDemandQty).withShippedQty(oldShipped);
    }

    public void updateShipped(BigDecimal shipped) {
        var shippedQty = shipped != null ? shipped : BigDecimal.ZERO;
        this.quantity = this.quantity.withShippedQty(shippedQty);
    }

    public boolean hasShippedAll() {
        return this.quantity.hasShippedAll();
    }

    public boolean isPendingAny() {
        return this.quantity.isPendingAny();
    }

}

