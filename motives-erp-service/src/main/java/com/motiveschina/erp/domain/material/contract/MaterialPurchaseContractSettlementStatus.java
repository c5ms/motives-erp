package com.motiveschina.erp.domain.material.contract;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum MaterialPurchaseContractSettlementStatus implements DomainEnum {
    /**
     * 待结算
     */
    PENDING,
    /**
     * 结算种
     */
    IN_PROGRESS,
    /**
     * 已结算
     */
    COMPLETED;
}

