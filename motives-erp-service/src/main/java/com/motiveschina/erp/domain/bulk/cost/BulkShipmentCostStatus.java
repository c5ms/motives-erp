package com.motiveschina.erp.domain.bulk.cost;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum BulkShipmentCostStatus implements DomainEnum {
    DRAFT,
    SUBMITTED,
    EFFECTIVE,
    CANCELLED
}
