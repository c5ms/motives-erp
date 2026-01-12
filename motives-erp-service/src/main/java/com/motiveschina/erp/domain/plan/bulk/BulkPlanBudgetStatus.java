package com.motiveschina.erp.domain.plan.bulk;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum BulkPlanBudgetStatus implements DomainEnum {
    /** 待完成 */
    PENDING,
    /** 进行中 */
    ONGOING,
    /** 已完成 */
    COMPLETED;
}
