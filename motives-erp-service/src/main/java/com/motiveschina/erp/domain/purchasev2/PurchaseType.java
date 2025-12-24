package com.motiveschina.erp.domain.purchasev2;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum PurchaseType implements DomainEnum {
    /** 客户指定采购 */
    CUSTOMER_SPECIFIED,
    /** 自主开发采购 */
    AUTONOMOUS_DEVELOPMENT;
}
