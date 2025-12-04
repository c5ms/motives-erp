package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SalesOrderExecutionBudgetStatus implements DomainEnum {

    PENDING("PENDING", "待完成"),
    COMPLETED("COMPLETED", "已完成");

    private final String code;
    private final String label;

}
