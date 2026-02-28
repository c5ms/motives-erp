package com.motiveschina.erp.domain.bulk.shipment;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum BulkShipmentDelivering implements DomainEnum {
    /**
     * 计划中
     */
    DRAFT,
    /**
     * 已委托
     */
    REQUESTED,
    /**
     * 已订舱
     */
    BOOKED,
    /**
     * 已齐货
     */
    CARGO_READY,
    /**
     * 已出运
     */
    SHIPPED,
    /**
     * 已送达
     */
    COMPLETED
}
