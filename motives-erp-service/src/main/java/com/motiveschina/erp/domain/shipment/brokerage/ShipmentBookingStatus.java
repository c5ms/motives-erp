package com.motiveschina.erp.domain.shipment.commission;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum ShipmentBookingStatus implements DomainEnum {
    PENDING,
    WAREHOUSING,
    WAREHOUSED,
    COMPLETED,
    REJECTED;

    public boolean isPending() {
        return this == PENDING;
    }

    public boolean isWarehousing() {
        return this == WAREHOUSING;
    }

    public boolean isWarehoused() {
        return this == WAREHOUSED;
    }

    public boolean isCompleted() {
        return this == COMPLETED;
    }

    public boolean isRejected() {
        return this == REJECTED;
    }
}
