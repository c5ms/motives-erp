package com.motiveschina.erp.domain.core.model;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 地域，用来标识是国内还是国外
 */
public enum Region implements DomainEnum {

    /**
     * 国内
     */
    DOMESTIC,

    /**
     * 海外
     */
    OVERSEAS
}
