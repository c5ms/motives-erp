package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum SalesOrderExecutionBudgetStatus implements DomainEnum {
    /** 待完成 */
    PENDING,
    /** 已完成 */
    COMPLETED;
}
