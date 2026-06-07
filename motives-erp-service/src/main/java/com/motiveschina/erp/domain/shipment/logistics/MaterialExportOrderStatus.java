package com.motiveschina.erp.domain.shipment.logistics;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum MaterialExportOrderStatus implements DomainEnum {
    DRAFT,
    SUBMITTED,
    COMPLETED;

    public boolean isDraft() { return this == DRAFT; }
    public boolean isSubmitted() { return this == SUBMITTED; }
    public boolean isCompleted() { return this == COMPLETED; }
}
