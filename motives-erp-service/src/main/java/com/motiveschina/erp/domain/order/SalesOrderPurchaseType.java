package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 采购类型枚举
 */
@Getter
@AllArgsConstructor
public enum SalesOrderPurchaseType implements DomainEnum {
    SELF_PURCHASE("SELF_PURCHASE", "自主采购"),
    CUSTOMER_ASSIGNED("CUSTOMER_ASSIGNED", "客户指定"),
    FACTORY_PURCHASE ("FACTORY_PURCHASE", "工厂采购"),
    PRE_PURCHASE("PRE_PURCHASE", "预下采购");

    private final String code;
    private final String label;
}
