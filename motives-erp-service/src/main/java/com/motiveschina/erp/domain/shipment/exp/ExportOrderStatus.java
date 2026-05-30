package com.motiveschina.erp.domain.shipment.exp;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum ExportOrderStatus implements DomainEnum {
    DRAFT,
    SUBMITTED,
    COMPLETED;

    public Boolean isDraft() {
        return this == DRAFT;
    }

    public Boolean isSubmitted() {
        return this == SUBMITTED;
    }

    public Boolean isCompleted() {
        return this == COMPLETED;
    }
}
