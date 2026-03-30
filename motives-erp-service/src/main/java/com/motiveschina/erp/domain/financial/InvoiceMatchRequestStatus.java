package com.motiveschina.erp.domain.financial;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum InvoiceMatchRequestStatus implements DomainEnum {
    DRAFT,
    EFFECTIVE,
    CANCELLED
}
