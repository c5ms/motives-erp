package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum OrderBudgetStatus implements DomainEnum {

    PENDING("PENDING", "未做预算"),
    DRAFT("DRAFT", "草稿"),
    EFFECTIVE("EFFECTIVE", "已完成");

    private final String code;
    private final String label;

}
