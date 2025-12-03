package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SalesOrderExecutionBudgetStatus implements DomainEnum {

    UNFINISHED("UNFINISHED", "未完成"),
    PARTIALLY_DONE("PARTIALLY_DONE", "部分完成"),
    DONE("DONE", "已完成");

    private final String code;
    private final String label;

}
