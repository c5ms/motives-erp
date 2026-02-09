package com.motiveschina.erp.domain.material.contract;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum MaterialPurchaseContractStatus implements DomainEnum {
    DRAFT,
    /**
     * 审批中
     */
    REVIEW,
    /**
     * 审批拒绝
     */
    REFUSE,
    EFFECTIVE,
    REVOKED;
}

