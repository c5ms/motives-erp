package com.motiveschina.erp.domain.purchase.receipt;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum MaterialReceiptStatus implements DomainEnum {
    DRAFT,
    EFFECTIVE,
    REVOKED;
}
