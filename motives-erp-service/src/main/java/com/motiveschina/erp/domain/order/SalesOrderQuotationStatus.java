package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SalesOrderQuotationStatus implements DomainEnum {

    UNBOUND("UNBOUND", "待绑定"),
    BOUND("BOUND", "已绑定");

    private final String code;
    private final String label;

}
