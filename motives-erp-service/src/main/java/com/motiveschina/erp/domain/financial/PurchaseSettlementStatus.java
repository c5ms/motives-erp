package com.motiveschina.erp.domain.financial;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum PurchaseSettlementStatus implements DomainEnum {
    /** 未结算 */
    UNSETTLED,
    /** 部分结算 */
    PARTIALLY_SETTLED,
    /** 已结算 */
    FULLY_SETTLED,


}
