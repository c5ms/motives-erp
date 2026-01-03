package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum PurchasePurpose implements DomainEnum {
    /**
     * 大货订单
     */
    BULK_ORDER,
    /**
     * 物料销售
     */
    MATERIAL_SALES;
}
