package com.motiveschina.erp.domain.material.purchase;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum MaterialPurchaseContractStatus implements DomainEnum {
    DRAFT(false),
    /**
     * 审批中
     */
    REVIEW(false),
    /**
     * 审批拒绝
     */
    REFUSE(false),

    EFFECTIVE(true),

    REVOKED(false);

    private final boolean allowReceive;
}

