package com.motiveschina.erp.domain.shared.model;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum PartnerType implements DomainEnum {
    /**
     * 我司
     */
    SELF,
    /**
     * 供应商
     */
    SUPPLIER,
    /**
     * 加工厂
     */
    FACTORY,
    /**
     * 客户
     */
    CUSTOMER,
    /**
     * 银行
     */
    BANK;
}
