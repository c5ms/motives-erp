package com.motiveschina.erp.domain.common.clause;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ClauseType implements DomainEnum {

    SALES_CONTRACT("SC", "销售合同"),
    PRODUCTION_CONTRACT("PC", "加工合同"),
    PURCHASE_CONTRACT("PC", "采购合同");

    private final String code;
    private final String label;
}
