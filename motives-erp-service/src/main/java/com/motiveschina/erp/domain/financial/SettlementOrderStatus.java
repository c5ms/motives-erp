package com.motiveschina.erp.domain.financial;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum SettlementOrderStatus implements DomainEnum {
    /**
     * 未结算
     */
    UNSETTLED,
    /**
     * 已结算
     */
    SETTLED;
}
