package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum SalesOrderStatus implements DomainEnum {
    /** 草稿 */
    DRAFT,
    /** 已生效 */
    EFFECTIVE;
}
