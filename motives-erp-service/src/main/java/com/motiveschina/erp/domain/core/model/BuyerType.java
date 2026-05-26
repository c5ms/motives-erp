package com.motiveschina.erp.domain.core.model;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum BuyerType implements DomainEnum {
    CUSTOMER("客户"),
    COMPANY("主体/本公司"),
    FACTORY("工厂");

    private final String label;
}