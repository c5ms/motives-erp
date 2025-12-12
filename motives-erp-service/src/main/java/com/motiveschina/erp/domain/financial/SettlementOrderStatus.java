package com.motiveschina.erp.domain.financial;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum SettlementOrderStatus implements DomainEnum {
    /** 未支付 */
    UNPAID,
    /** 支付成功 */
    PAID_SUCCESS;
}
