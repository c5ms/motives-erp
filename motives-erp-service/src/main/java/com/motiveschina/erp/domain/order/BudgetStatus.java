package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum BudgetStatus implements DomainEnum {

    NONE("NONE", "未做预算"),
    DRAFT("DRAFT", "草稿（未完成）"),
    DONE("DONE", "已完成");

    private final String code;
    private final String label;

}
