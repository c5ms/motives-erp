package com.motiveschina.erp.domain.logistics.order;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum DeliveryOrderBudgetStatus implements DomainEnum {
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
