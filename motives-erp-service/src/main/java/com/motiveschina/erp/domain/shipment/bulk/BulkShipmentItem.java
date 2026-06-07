package com.motiveschina.erp.domain.shipment.bulk;

import com.motiveschina.erp.domain.bulk.order.BulkOrderItem;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

@Entity
@Table(name = "bulk_shipment_item")
@Getter
@Setter
@FieldNameConstants
public class BulkShipmentItem extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_shipment_id")
    private BulkShipment bulkShipment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_order_item_id")
    private BulkOrderItem bulkOrderItem;

    @Column(name = "size", length = 50)
    private String size;

    @Column(name = "color", length = 100)
    private String color;

    @Column(name = "ship_quantity")
    private Integer shipQuantity = 0;

    @Column(name = "remark", length = 500)
    private String remark;
}
