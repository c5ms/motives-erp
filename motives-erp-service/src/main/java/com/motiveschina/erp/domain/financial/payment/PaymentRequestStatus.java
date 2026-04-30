package com.motiveschina.erp.domain.financial.payment;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum PaymentRequestStatus implements DomainEnum {
    DRAFT,
    SUBMITTED,
    PAID
}
