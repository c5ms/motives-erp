package com.motiveschina.erp.domain.shipment.sinosure;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum SinosureStatus implements DomainEnum {
    DRAFT,
    EFFECTIVE;

    public boolean isDraft() {
        return this == DRAFT;
    }

    public boolean isEffective() {
        return this == EFFECTIVE;
    }
}