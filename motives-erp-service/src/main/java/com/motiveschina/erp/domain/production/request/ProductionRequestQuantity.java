package com.motiveschina.erp.domain.production.request;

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
public class ProductionRequestQuantity {

    /**
     * 需求数量
     */
    @Column(name = "demand_qty")
    private Integer demand = 0;

    /**
     * 已排产数量
     */
    @Column(name = "scheduled_qty")
    private Integer scheduled = 0;

    /**
     * 已生产数量
     */
    @Column(name = "produced_qty")
    private Integer produced = 0;



    protected ProductionRequestQuantity() {
    }

    public ProductionRequestQuantity(Integer demand, Integer scheduled, Integer produced) {
        this.setDemand(demand != null ? demand : 0);
        this.setScheduled(scheduled != null ? scheduled : 0);
        this.setProduced(produced != null ? produced : 0);
    }

    public static ProductionRequestQuantity empty() {
        return new ProductionRequestQuantity();
    }

    public static ProductionRequestQuantity of(Integer demand, Integer scheduled, Integer produced) {
        return new ProductionRequestQuantity(demand, scheduled, produced);
    }

    public static ProductionRequestQuantity ofDemand(Integer demandQty) {
        if (demandQty == null || demandQty < 0) {
            throw new IllegalArgumentException("需求数量不能为负数");
        }
        return of(demandQty, 0, 0);
    }

    public ProductionRequestQuantity withDemand(Integer demand) {
        return of(demand, scheduled, produced);
    }

    public ProductionRequestQuantity withScheduled(Integer scheduled) {
        return of(demand, scheduled, 0);
    }

    public ProductionRequestQuantity withProduced(Integer produced) {
        return of(demand, scheduled, produced);
    }

}
