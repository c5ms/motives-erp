package com.motiveschina.erp.domain.shared.model;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum FeeBearer implements DomainEnum {
    COMPANY("公司承担"),
    CUSTOMER("客户承担"),
    OTHER("其他方承担");

    private final String label;
}