package com.motiveschina.erp.domain.material.prepare;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum MaterialPrepOrderPurpose implements DomainEnum {
    /**
     * 客户要求提前备料
     */
    CUSTOMER_REQUIRED,
    /**
     * 自主发起备料
     */
    INTERNAL_REQUIRED;
}
