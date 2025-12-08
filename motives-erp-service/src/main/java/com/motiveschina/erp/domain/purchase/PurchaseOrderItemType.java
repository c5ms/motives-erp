package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum PurchaseOrderItemType implements DomainEnum {
    /** 客户指定 */
    CUSTOMER_SPECIFIED,
    /** 自主开发 */
    SELF_DEVELOPED;
}
