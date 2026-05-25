package com.motiveschina.erp.domain.shipment.order;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum ShipmentOrderStatus implements DomainEnum {
    DRAFT,
    EFFECTIVE;

    public Boolean isDraft() {
        return this == DRAFT;
    }

    public Boolean isEffective() {
        return this == EFFECTIVE;
    }
}
