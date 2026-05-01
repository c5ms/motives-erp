package com.motiveschina.erp.domain.financial.invoice;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum InvoiceMatchStatus implements DomainEnum {
    BALANCED,
    SURPLUS,
    DEFICIT
}
