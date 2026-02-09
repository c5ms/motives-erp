package com.motiveschina.erp.domain.financial;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum SettlementRequestOrderPaymentStatus implements DomainEnum {
    /**
     * 未支付
     */
    UNPAID,
    /**
     * 支付中
     */
    PAYING,
    /**
     * 支付成功
     */
    PAID_SUCCESS,
    /**
     * 支付失败
     */
    PAID_FAIL;


}
