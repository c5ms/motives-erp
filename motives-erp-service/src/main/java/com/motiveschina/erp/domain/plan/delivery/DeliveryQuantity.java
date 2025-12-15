package com.motiveschina.erp.domain.plan.delivery;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

/**
 * 出货进度数量
 * <p>
 * 跟踪出货任务的出货进度。
 */
@Embeddable
@Getter
@Setter(AccessLevel.PROTECTED)
@EqualsAndHashCode
public class DeliveryQuantity {

    /**
     * 待出货
     */
    @Column(name = "delivery_pending_qty", nullable = false)
    private Integer deliveryPending = 0;

    /**
     * 已出货
     */
    @Column(name = "delivery_actual_qty", nullable = false)
    private Integer deliveryActual = 0;

    public static DeliveryQuantity empty() {
        return new DeliveryQuantity();
    }

    public static DeliveryQuantity of(Integer deliveryPending, Integer deliveryActual) {
        var quantity = new DeliveryQuantity();
        quantity.setDeliveryPending(deliveryPending != null ? deliveryPending : 0);
        quantity.setDeliveryActual(deliveryActual != null ? deliveryActual : 0);
        return quantity;
    }

    /**
     * 根据需求数量创建
     *
     * @param demandQty 需求数量
     */
    public static DeliveryQuantity ofDemand(Integer demandQty) {
        if (demandQty == null || demandQty < 0) {
            throw new IllegalArgumentException("需求数量不能为负数");
        }
        return of(demandQty, 0);
    }

}
