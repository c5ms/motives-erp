package com.motiveschina.erp.domain.financial.payment;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum PaymentRequestBiz implements DomainEnum {
    PURCHASE,
    PRODUCTION,
    PURCHASE_ADVANCE,
    PRODUCTION_ADVANCE,
    LOGISTICS,
    DELIVERY_BOOKING_SETTLEMENT,
    OTHER_FEE
}
