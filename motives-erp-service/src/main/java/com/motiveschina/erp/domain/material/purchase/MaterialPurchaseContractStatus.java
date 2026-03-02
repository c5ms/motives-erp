package com.motiveschina.erp.domain.material.purchase;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum MaterialPurchaseContractStatus implements DomainEnum {
    DRAFT,
    REVIEW,
    REFUSE,
    EFFECTIVE,
    REVOKED;
}

