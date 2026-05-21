package com.motiveschina.erp.domain.purchase.order;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PurchaseOrderStatus implements DomainEnum {
    DRAFT,
    REVIEWING,
    EFFECTIVE,
    REVOKED,
    REFUSED,
    INVALID
}

