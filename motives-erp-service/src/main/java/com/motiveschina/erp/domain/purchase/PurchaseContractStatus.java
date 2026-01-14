package com.motiveschina.erp.domain.purchase;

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

