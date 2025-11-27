package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SalesOrderType implements DomainEnum {

    DOMESTIC("DOMESTIC", "内贸"),
    FOREIGN("FOREIGN", "外贸");

    private final String code;
    private final String label;
}
