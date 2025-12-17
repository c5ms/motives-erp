package com.motiveschina.erp.domain.production;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum ProductionOrderStatus implements DomainEnum {
    /** 草稿 */
    DRAFT,
    /** 生效 */
    EFFECTIVE;
}
