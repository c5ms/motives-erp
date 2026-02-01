package com.motiveschina.erp.domain.material.receipt;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum MaterialReceiptStatus implements DomainEnum {
    DRAFT,
    EFFECTIVE,
    REVOKED;
}
