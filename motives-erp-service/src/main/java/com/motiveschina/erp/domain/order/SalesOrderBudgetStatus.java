package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum SalesOrderBudgetStatus implements DomainEnum {
    /** 待完成 */
    PENDING,
    /** 制作中 */
    DRAFT,
    /** 已完成 */
    COMPLETED;
}
