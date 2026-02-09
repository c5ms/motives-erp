package com.motiveschina.erp.domain.bulk.budget;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum BulkBudgetStatus implements DomainEnum {
    /**
     * 草稿
     */
    DRAFT,
    /**
     * 已生效
     */
    EFFECTIVE,
    /**
     * 已撤销
     */
    REVOKED;
}
