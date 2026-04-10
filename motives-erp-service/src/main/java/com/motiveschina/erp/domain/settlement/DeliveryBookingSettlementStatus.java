package com.motiveschina.erp.domain.settlement;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum DeliveryBookingSettlementStatus implements DomainEnum {
    DRAFT,
    EFFECTIVE,
    CANCELED
}