package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum SalesOrderPlanProductionStatus implements DomainEnum {
    /** 待提交 */
    PENDING,
    /** 已完成 */
    COMPLETED;
}
