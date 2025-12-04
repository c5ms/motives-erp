package com.motiveschina.erp.domain.shared.no;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum NoType implements DomainEnum {
    UNK("UNK", "未知"),
    SALES_ORDER("SO", "销售订单"),
    QUOTATION("BJD", "报价单"),
    SALES_ORDER_EXECUTION("GD", "跟单计划");

    private final String code;
    private final String label;

}
