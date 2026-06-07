package com.motiveschina.erp.domain.shipment.commission;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 运输委托单状态
 */
public enum TransportOrderStatus implements DomainEnum {
    DRAFT,
    COMPLETED;

    public boolean isDraft() {
        return this == DRAFT;
    }

    public boolean isCompleted() {
        return this == COMPLETED;
    }
}
