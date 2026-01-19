package com.motiveschina.erp.domain.bulk.order;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum BulkOrderQuotationStatus implements DomainEnum {
    /** 待完成 */
    PENDING,
    /** 已完成 */
    COMPLETED;
}
