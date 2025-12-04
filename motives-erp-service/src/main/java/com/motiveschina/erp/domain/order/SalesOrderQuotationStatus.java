package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SalesOrderQuotationStatus implements DomainEnum {

    PENDING("PENDING", "未完成"),
    EFFECTIVE("EFFECTIVE", "已完成");

    private final String code;
    private final String label;

}
