package com.motiveschina.erp.domain.bulk.shipment;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum BulkShipmentStatus implements DomainEnum {
    /**
     * 计划中
     */
    DRAFT,
    /**
     * 已委托
     */
    REQUESTED,
    /**
     * 已受理（已加入订舱、尚未订舱）
     */
    ACCEPTED,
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
