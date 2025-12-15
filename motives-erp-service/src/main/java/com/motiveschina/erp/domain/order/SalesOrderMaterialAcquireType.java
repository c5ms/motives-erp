package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 采购类型枚举
 */
public enum SalesOrderMaterialAcquireType implements DomainEnum {
    /**
     * 我司采购
     */
    SELF_PURCHASE,
    /**
     * 客户提供
     */
    CUSTOMER_PROVIDED,
    /**
     * 工厂采购
     */
    FACTORY_PURCHASE;
}
