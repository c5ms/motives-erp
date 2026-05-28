package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum PurchaseSampleApplicationStatus implements DomainEnum {
    DRAFT,
    SUBMITTED,
    PURCHASE_CONFIRMED,
    APPROVED,
    REJECTED,
    REVOKED,
    PAID
}