package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 采购类型枚举
 */
@Getter
@AllArgsConstructor
public enum SalesOrderMaterialAcquireType implements DomainEnum {
    SELF_PURCHASE("SELF_PURCHASE", "我司采购"),
    CUSTOMER_PROVIDED("CUSTOMER_PROVIDED", "客户提供"),
    FACTORY_PURCHASE ("FACTORY_PURCHASE", "工厂采购");

    private final String code;
    private final String label;
}
