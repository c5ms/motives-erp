package com.motiveschina.erp.domain.material.receive;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum MaterialReceiptStatus implements DomainEnum {
    DRAFT,
    REVIEW,
    EFFECTIVE,
    REFUSE,
    CANCELED
}
