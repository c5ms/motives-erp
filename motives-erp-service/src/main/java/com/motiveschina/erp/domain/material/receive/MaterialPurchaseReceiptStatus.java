package com.motiveschina.erp.domain.material.receive;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum MaterialPurchaseReceiptStatus implements DomainEnum {
    DRAFT,
    EFFECTIVE,
    CANCELED;
}
