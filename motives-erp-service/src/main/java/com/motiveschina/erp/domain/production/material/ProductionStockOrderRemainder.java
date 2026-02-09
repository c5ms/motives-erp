package com.motiveschina.erp.domain.production.material;

import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

@Entity
@Table(name = "production_stock_order_remainder")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class ProductionStockOrderRemainder extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "production_stock_order_id")
    private ProductionStockOrder productionStockOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "production_schedule_id")
    private ProductionSchedule productionSchedule;

    @Column(name = "bulk_order_id")
    private Long bulkOrderId;

    /**
     * 出运数量（用于计算理论消耗数量，来源于大货出运明细）
     */
    @Column(name = "shipment_qty")
    private Integer shipmentQty;

    /**
     * 大货出运单明细ID
     */
    @Column(name = "bulk_shipment_item_id")
    private Long bulkShipmentItemId;

}
