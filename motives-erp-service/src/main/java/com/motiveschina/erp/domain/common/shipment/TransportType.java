package com.motiveschina.erp.domain.common.shipment;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum TransportType implements DomainEnum {
    /**
     * 快递
     */
    EXPRESS,
    /**
     * 国内陆运
     */
    DOMESTIC_LAND,
    /**
     * 国际陆运
     */
    INTERNATIONAL_LAND,
    /**
     * 空运
     */
    AIR_FREIGHT,
    /**
     * 海运
     */
    SEA_FREIGHT;
}
