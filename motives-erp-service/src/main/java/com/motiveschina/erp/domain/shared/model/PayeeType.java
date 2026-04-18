package com.motiveschina.erp.domain.shared.model;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PayeeType implements DomainEnum {
    SUPPLIER("供应商"),
    FACTORY("加工厂"),
    CUSTOMER("客户"),
    FORWARDER("货代"),
    THIRD_COMPANY("第三方公司");

    private final String label;
}