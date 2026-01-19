package com.motiveschina.erp.domain.production.plan;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

/**
 * 生产进度数量
 * <p>
 * 跟踪生产任务的排产进度和生产进度。
 * <p>
 * 排产进度：scheduled / demand
 * <p>
 * 生产进度：produced / demand
 */
@Embeddable
@With
@Getter
@Setter(AccessLevel.PROTECTED)
@EqualsAndHashCode
public class ProductionPlanQuantity {

    /**
     * 需求数量
     */
    @Column(name = "demand_qty", nullable = false)
    private Integer demand = 0;

    /**
     * 已排产数量
     */
    @Column(name = "scheduled_qty", nullable = false)
    private Integer scheduled = 0;

    /**
     * 已生产数量
     */
    @Column(name = "produced_qty", nullable = false)
    private Integer produced = 0;



    protected ProductionPlanQuantity() {
    }

    public ProductionPlanQuantity(Integer demand, Integer scheduled, Integer produced) {
        this.setDemand(demand != null ? demand : 0);
        this.setScheduled(scheduled != null ? scheduled : 0);
        this.setProduced(produced != null ? produced : 0);
    }

    public static ProductionPlanQuantity empty() {
        return new ProductionPlanQuantity();
    }

    public static ProductionPlanQuantity of(Integer demand, Integer scheduled, Integer produced) {
        return new ProductionPlanQuantity(demand, scheduled, produced);
    }

    public static ProductionPlanQuantity ofDemand(Integer demandQty) {
        if (demandQty == null || demandQty < 0) {
            throw new IllegalArgumentException("需求数量不能为负数");
        }
        return of(demandQty, 0, 0);
    }

    public ProductionPlanQuantity withDemand(Integer demand) {
        return of(demand, scheduled, produced);
    }

    public ProductionPlanQuantity withScheduled(Integer scheduled) {
        return of(demand, scheduled, 0);
    }

    public ProductionPlanQuantity withProduced(Integer produced) {
        return of(demand, scheduled, produced);
    }

}
