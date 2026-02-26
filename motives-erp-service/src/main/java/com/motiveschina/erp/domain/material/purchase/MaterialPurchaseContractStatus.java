package com.motiveschina.erp.domain.material.purchase;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum MaterialPurchaseContractStatus implements DomainEnum {
    DRAFT(false,true),

    REVIEW(false,false),

    REFUSE(false,true),

    EFFECTIVE(true,true),

    REVOKED(false,false);

    private final boolean allowEdit;
    private final boolean allowReceive;

}

