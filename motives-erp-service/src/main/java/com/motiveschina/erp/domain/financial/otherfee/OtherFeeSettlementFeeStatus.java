package com.motiveschina.erp.domain.financial.otherfee;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum OtherFeeSettlementFeeStatus implements DomainEnum {
    NOT_ASSOCIATED,
    ASSOCIATED_PENDING,
    ASSOCIATED_EFFECTIVE,
    ASSOCIATED_PAID
}