package com.motiveschina.erp.domain.bulk.shipment;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum BulkShipmentDeliveryStatus implements DomainEnum {
    PENDING,   // 待处理
    ONGOING,   // 已受理
    BOOKED,      // 已订舱
    CARGO_READY, // 已齐货
    SHIPPED,     // 已出运
    DELIVERED;   // 已送达
}
