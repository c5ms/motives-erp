package com.motiveschina.erp.domain.bulk.shipment;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum BulkShipmentType implements DomainEnum {
    /** 订舱委托 */
    BOOKING_ENTRUSTMENT,
    /** 出运委托 */
    SHIPMENT_ENTRUSTMENT;
}
