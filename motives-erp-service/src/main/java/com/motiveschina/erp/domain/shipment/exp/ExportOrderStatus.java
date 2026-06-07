package com.motiveschina.erp.domain.shipment.exp;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum ExportOrderStatus implements DomainEnum {
    PENDING,
    COMPLETED,
    CANCELLED;

    public boolean isPending() {
        return this == PENDING;
    }

    public boolean isCompleted() {
        return this == COMPLETED;
    }

    public boolean isCancelled() {
        return this == CANCELLED;
    }
}
