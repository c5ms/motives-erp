package com.motiveschina.erp.domain.bulk.shipment;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum BulkShipmentStatus implements DomainEnum {
    DRAFT,      // 草稿中
    EFFECTIVE   // 已走货
}
