package com.motiveschina.erp.domain.shipment.logistics;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum MaterialExportOrderStatus implements DomainEnum {
    DRAFT,
    COMPLETED;

    public boolean isDraft() { return this == DRAFT; }
    public boolean isCompleted() { return this == COMPLETED; }
}
