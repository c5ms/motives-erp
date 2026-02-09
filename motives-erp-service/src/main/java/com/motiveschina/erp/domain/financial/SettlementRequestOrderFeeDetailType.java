package com.motiveschina.erp.domain.financial;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum SettlementRequestOrderFeeDetailType implements DomainEnum {
    /**
     * 扣款
     */
    DEDUCTION,
    /**
     * 补款
     */
    ADDITION;


}
