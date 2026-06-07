package com.motiveschina.erp.domain.shipment.commission;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum ExportOrderStatus implements DomainEnum {
    PENDING,
    COMPLETED,
    REJECTED;

    public boolean isPending() {
        return this == PENDING;
    }

    public boolean isCompleted() {
        return this == COMPLETED;
    }

    public boolean isRejected() {
        return this == REJECTED;
    }
}
