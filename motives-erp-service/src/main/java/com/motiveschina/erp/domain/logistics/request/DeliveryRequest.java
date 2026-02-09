package com.motiveschina.erp.domain.logistics.request;

import com.motiveschina.erp.domain.logistics.core.DeliveryType;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

@Table(name = "delivery_request")
@Entity
@Getter
@Setter
@FieldNameConstants
public class DeliveryRequest extends AbstractDomainRoot {

    @Enumerated(EnumType.STRING)
    @Column(name = "delivery_type", length = 20)
    private DeliveryType deliveryType = DeliveryType.BULK;

    @Column(name = "bulk_shipment_id")
    private Long bulkShipmentId;

    @Column(name = "delivery_order_id")
    private Long deliveryOrderId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private DeliveryRequestStatus status = DeliveryRequestStatus.PENDING;

    public void assignTo(Long deliveryOrderId) {
        AssertionUtils.must(this.status == DeliveryRequestStatus.PENDING, "出运申请状态无效");
        this.deliveryOrderId = deliveryOrderId;
        this.status = DeliveryRequestStatus.ONGOING;
    }

    public void unassign() {
        AssertionUtils.must(this.status == DeliveryRequestStatus.ONGOING, "出运申请状态无效");
        this.deliveryOrderId = null;
        this.status = DeliveryRequestStatus.PENDING;
    }
}
