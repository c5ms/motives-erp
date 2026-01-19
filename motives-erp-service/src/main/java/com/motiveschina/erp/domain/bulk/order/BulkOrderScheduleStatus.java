package com.motiveschina.erp.domain.bulk.order;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum BulkOrderScheduleStatus implements DomainEnum {
    /** 待申请 */
    PENDING,
    /** 排产中 */
    IN_PROGRESS,
    /** 已完成 */
    COMPLETED;
}
