package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 采购类型枚举
 */
@Getter
@AllArgsConstructor
public enum SalesOrderMaterialStatus implements DomainEnum {
    UNPLACED_ORDER("UNPLACED_ORDER", "未下单"),
    ORDER_CONFIRMED("ORDER_CONFIRMED", "已下单"),
    NO_NEED_TO_ORDER ("NO_NEED_TO_ORDER", "无需下单");

    private final String code;
    private final String label;
}
