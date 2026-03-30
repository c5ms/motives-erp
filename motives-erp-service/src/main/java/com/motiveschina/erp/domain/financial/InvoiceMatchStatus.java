package com.motiveschina.erp.domain.financial;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum InvoiceMatchStatus implements DomainEnum {
    BALANCED,
    SURPLUS,
    DEFICIT
}