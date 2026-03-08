package com.motiveschina.erp.domain.bulk.order;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum BulkOrderStatus implements DomainEnum {
    /**
     * 草稿
     */
    DRAFT,
    /**
     * 已生效
     */
    EFFECTIVE,
    /**
     * 已完成
     */
    COMPLETED
}
