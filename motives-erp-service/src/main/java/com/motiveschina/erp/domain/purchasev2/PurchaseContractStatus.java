package com.motiveschina.erp.domain.purchasev2;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum PurchaseContractStatus implements DomainEnum {
    PENDING,
    DRAFT,
    EFFECTIVE,
    REVOKED;
}

