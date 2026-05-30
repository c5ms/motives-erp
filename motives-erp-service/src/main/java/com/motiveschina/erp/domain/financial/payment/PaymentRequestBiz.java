package com.motiveschina.erp.domain.financial.payment;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum PaymentRequestBiz implements DomainEnum {
    PURCHASE,
    PRODUCTION,
    PURCHASE_ADVANCE,
    PRODUCTION_ADVANCE,
    LOGISTICS,
    LOGISTICS_ACCEPTANCE_SETTLEMENT,
    OTHER_FEE,
    SAMPLE_FEE,
    TARIFF_SETTLEMENT
}
