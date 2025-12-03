package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SalesOrderBudgetStatus implements DomainEnum {

    PENDING("PENDING", "未制作"),
    DRAFT("DRAFT", "制作中"),
    EFFECTIVE("EFFECTIVE", "已完成");

    private final String code;
    private final String label;

}
