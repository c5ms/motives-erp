package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum SalesOrderScheduleStatus implements DomainEnum {
    /** 待申请 */
    PENDING,
    /** 排产中 */
    IN_PROGRESS,
    /** 已完成 */
    COMPLETED;
}
