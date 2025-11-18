package com.motiveschina.erp.domain.common.clause;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ClauseType implements DomainEnum {

    SALES_CONTRACT("SALES_CONTRACT", "销售合同"),
    PRODUCTION_CONTRACT("PRODUCTION_CONTRACT", "加工合同"),
    PURCHASE_CONTRACT("PURCHASE_CONTRACT", "采购合同");

    private final String code;
    private final String label;
}
