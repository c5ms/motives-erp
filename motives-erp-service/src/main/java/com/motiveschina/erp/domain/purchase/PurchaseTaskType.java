package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum PurchaseTaskType implements DomainEnum {
    /**
     * 为销售订单而采购
     */
    FOR_SALES_ORDER,
    /**
     * 不然还能为了啥？
     */
    OTHERS,
}
