package com.motiveschina.erp.domain.shipment.customs;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum CustomsAcceptanceStatus implements DomainEnum {
    DRAFT,
    EFFECTIVE;

    public Boolean isDraft() {
        return this == DRAFT;
    }

    public Boolean isEffective() {
        return this == EFFECTIVE;
    }
}
