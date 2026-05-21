package com.motiveschina.erp.domain.core.model;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 出运责任方枚举
 */
@Getter
@AllArgsConstructor
public enum ShipmentResponsibility implements DomainEnum {
    OUR_COMPANY("我司运输"),
    SUPPLIER("供应商送货");

    private final String label;
}