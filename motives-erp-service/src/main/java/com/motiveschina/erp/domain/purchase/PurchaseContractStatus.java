package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum PurchaseContractStatus implements DomainEnum {
    PENDING,
    DRAFT,
    EFFECTIVE,
    REVOKED;
}

