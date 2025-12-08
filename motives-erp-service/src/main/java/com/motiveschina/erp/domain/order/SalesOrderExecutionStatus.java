package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum SalesOrderExecutionStatus implements DomainEnum {
    /** 草稿 */
    DRAFT,
    /** 已生效 */
    EFFECTIVE,
    /** 已结束 */
    CLOSED;
}
