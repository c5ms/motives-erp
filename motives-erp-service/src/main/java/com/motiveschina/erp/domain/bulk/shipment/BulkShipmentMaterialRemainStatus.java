package com.motiveschina.erp.domain.bulk.shipment;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum BulkShipmentMaterialRemainStatus implements DomainEnum {
    /**
     * 待核料
     */
    PENDING,
    /**
     * 核料中
     */
    PROCESSING,
    /**
     * 核料完成
     */
    COMPLETED;
}
