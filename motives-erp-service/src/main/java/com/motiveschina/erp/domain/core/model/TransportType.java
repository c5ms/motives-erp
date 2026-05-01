package com.motiveschina.erp.domain.core.model;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 运输方式
 */
public enum TransportType implements DomainEnum {
    // 国际快递
    EXPRESS,
    // 国内陆运
    LAND_DOMESTIC,
    // 国际陆运
    LAND_INTERNATIONAL,
    // 空运
    AIR,
    // 海运
    SEA
}
