package com.motiveschina.erp.domain.purchase.contract;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum PurchaseContractSettlementStatus implements DomainEnum {
    /** 待结算 */
    PENDING,
    /** 结算种 */
    IN_PROGRESS,
    /** 已结算 */
    COMPLETED;
}

