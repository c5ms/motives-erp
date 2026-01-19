package com.motiveschina.erp.domain.purchase.contract;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum PurchaseContractStatus implements DomainEnum {
    DRAFT,
    /** 审批中 */
    REVIEW,
    /** 审批拒绝 */
    REFUSE,
    EFFECTIVE,
    REVOKED;
}

