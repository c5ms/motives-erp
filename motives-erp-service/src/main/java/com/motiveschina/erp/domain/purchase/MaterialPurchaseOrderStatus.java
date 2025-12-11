package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum MaterialPurchaseOrderStatus implements DomainEnum {
    /** 草稿 */
    DRAFT,
    /** 已提交 */
    SUBMITTED;
}
