package com.motiveschina.erp.domain.plan.production;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

/**
 * 生产进度数量
 * <p>
 * 跟踪生产任务的排产进度和生产进度。
 */
@Embeddable
@Getter
@Setter(AccessLevel.PROTECTED)
@EqualsAndHashCode
public class ProductionQuantity {

    /**
     * 待生产
     */
    @Column(name = "pending_qty", nullable = false)
    private Integer pending = 0;

    /**
     * 已排产
     */
    @Column(name = "scheduled_qty", nullable = false)
    private Integer scheduled = 0;

    /**
     * 已生产
     */
    @Column(name = "produced_qty", nullable = false)
    private Integer produced = 0;

    public static ProductionQuantity empty() {
        return new ProductionQuantity();
    }

    public static ProductionQuantity of(Integer pending, Integer scheduled, Integer produced) {
        var quantity = new ProductionQuantity();
        quantity.setPending(pending != null ? pending : 0);
        quantity.setScheduled(scheduled != null ? scheduled : 0);
        quantity.setProduced(produced != null ? produced : 0);
        return quantity;
    }

    public static ProductionQuantity ofDemand(Integer demandQty) {
        if (demandQty == null || demandQty < 0) {
            throw new IllegalArgumentException("需求数量不能为负数");
        }
        return of(demandQty, 0, 0);
    }
}
