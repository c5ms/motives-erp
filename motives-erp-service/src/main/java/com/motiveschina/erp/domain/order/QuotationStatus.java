package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum QuotationStatus implements DomainEnum {

    DRAFT("DRAFT", "草稿"),
    EFFECTIVE("EFFECTIVE", "已生效"),
    DISABLED("DISABLED", "已失效");

    private final String code;
    private final String label;

}
