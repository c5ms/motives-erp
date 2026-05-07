package com.motiveschina.erp.domain.financial.otherfee;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum FeeRelationType implements DomainEnum {
    BULK_ORDER("关联大货"),
    CUSTOMER("关联客户");

    private final String label;
}