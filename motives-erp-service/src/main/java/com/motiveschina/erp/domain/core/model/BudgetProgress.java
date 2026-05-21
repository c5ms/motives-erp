package com.motiveschina.erp.domain.core.model;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum BudgetProgress implements DomainEnum {
    // 待预算
    PENDING("待预算"),
    // 预算中
    ONGOING("预算中"),
    // 已预算
    COMPLETED("已预算");

    private final String label;
}