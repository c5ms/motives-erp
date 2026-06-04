package com.motiveschina.erp.domain.core.model;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 运输方式枚举
 */
public enum TransportMode implements DomainEnum {
    DOMESTIC_LAND,
    INTERNATIONAL_LAND,
    SEA,
    AIR
}