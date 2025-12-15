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
     * 待排产
     */
    @Column(name = "schedule_pending_qty", nullable = false)
    private Integer schedulePending = 0;

    /**
     * 已排产
     */
    @Column(name = "schedule_actual_qty", nullable = false)
    private Integer scheduleActual = 0;

    /**
     * 待生产
     */
    @Column(name = "production_pending_qty", nullable = false)
    private Integer productionPending = 0;

    /**
     * 已生产
     */
    @Column(name = "production_actual_qty", nullable = false)
    private Integer productionActual = 0;

    public static ProductionQuantity empty() {
        return new ProductionQuantity();
    }

    public static ProductionQuantity of(Integer schedulePending, Integer scheduleActual, Integer productionPending, Integer productionActual) {
        var quantity = new ProductionQuantity();
        quantity.setSchedulePending(schedulePending != null ? schedulePending : 0);
        quantity.setScheduleActual(scheduleActual != null ? scheduleActual : 0);
        quantity.setProductionPending(productionPending != null ? productionPending : 0);
        quantity.setProductionActual(productionActual != null ? productionActual : 0);
        return quantity;
    }

    /**
     * 根据需求数量创建
     *
     * @param demandQty 需求数量
     */
    public static ProductionQuantity ofDemand(Integer demandQty) {
        if (demandQty == null || demandQty < 0) {
            throw new IllegalArgumentException("需求数量不能为负数");
        }
        return of(demandQty, 0, 0, 0);
    }

}
