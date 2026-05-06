package com.motiveschina.erp.domain.financial.settlement;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum PurchaseSettlementStatus implements DomainEnum {
    DRAFT,
    EFFECTIVE,
    CANCELED
}
