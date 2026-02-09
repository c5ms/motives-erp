package com.motiveschina.erp.domain.financial;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum SettlementRequestStatus implements DomainEnum {
    /**
     * 未完成
     */
    PENDING,
    /**
     * 已完成
     */
    COMPLETED,
    /**
     * 已作废
     */
    CANCEL;
}
