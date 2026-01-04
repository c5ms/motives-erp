package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum PurchaseType implements DomainEnum {
    /**
     * 客户指定采购
     */
    CUSTOMER_SPECIFIED,
    /**
     * 自主开发采购
     */
    SELF_SPECIFIED;
}
