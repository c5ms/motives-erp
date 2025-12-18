package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum MaterialPurchaseContractStatus implements DomainEnum {
    /** 未作 */
    PENDING,
    /** 草稿 */
    DRAFT,
    /** 生效 */
    EFFECTIVE;
}
