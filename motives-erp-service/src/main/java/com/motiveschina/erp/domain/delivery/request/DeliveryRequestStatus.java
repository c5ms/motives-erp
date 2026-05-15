package com.motiveschina.erp.domain.delivery.request;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum DeliveryRequestStatus implements DomainEnum {
    DRAFT,
    EFFECTIVE;

    public Boolean isDraft() {
        return this == DRAFT;
    }

    public Boolean isEffective() {
        return this == EFFECTIVE;
    }
}