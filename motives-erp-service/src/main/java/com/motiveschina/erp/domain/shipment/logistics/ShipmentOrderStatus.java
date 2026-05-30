package com.motiveschina.erp.domain.shipment.logistics;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum ShipmentOrderStatus implements DomainEnum {
    DRAFT,
    PENDING,
    DECLARED;

    public boolean isDraft() {
        return this == DRAFT;
    }

    public boolean isPending() {
        return this == PENDING;
    }

    public boolean isDeclared() {
        return this == DECLARED;
    }
}