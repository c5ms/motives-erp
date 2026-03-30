package com.motiveschina.erp.domain.production.schedule;

import com.motiveschina.erp.domain.bulk.order.BulkOrderItem;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

@Entity
@Table(name = "production_schedule_item")
@Getter
@Setter
@FieldNameConstants
public class ProductionScheduleItem extends AbstractDomainRoot {

    /**
     * 排产
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "schedule_id")
    private ProductionSchedule schedule;

    /**
     * 订单明细（含订单id、订单item id）
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_order_item_id")
    private BulkOrderItem bulkOrderItem;

    /**
     * 排产数量
     */
    @Column(name = "schedule_qty")
    private Integer scheduleQty = 0;

    /**
     * 已走货数量
     */
    @Column(name = "delivered_qty")
    private Integer deliveredQty = 0;

}
