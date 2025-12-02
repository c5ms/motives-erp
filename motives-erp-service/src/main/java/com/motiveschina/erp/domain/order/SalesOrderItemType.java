package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SalesOrderItemType implements DomainEnum {

    PRODUCT("PRODUCT", "成品"),
    SAMPLE("SAMPLE", "样品");

    private final String code;
    private final String label;
}
