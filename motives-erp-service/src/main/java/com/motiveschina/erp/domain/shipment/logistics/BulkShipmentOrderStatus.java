package com.motiveschina.erp.domain.shipment.logistics;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum BulkShipmentOrderStatus implements DomainEnum {
    PROCESSING,
    COMPLETED;

    public boolean isProcessing() {
        return this == PROCESSING;
    }

    public boolean isCompleted() {
        return this == COMPLETED;
    }
}
