package com.motiveschina.erp.domain.financial.invoice;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 成衣发票对开记录状态
 */
public enum GarmentInvoiceCounterpartStatus implements DomainEnum {
    DRAFT,      // 草稿
    EFFECTIVE   // 已生效
}
