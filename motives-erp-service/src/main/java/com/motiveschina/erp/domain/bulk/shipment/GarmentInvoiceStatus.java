package com.motiveschina.erp.domain.bulk.shipment;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 成衣发票状态
 * <p>
 * 用于标记工厂是否已向外贸企业开具成衣发票
 * </p>
 */
public enum GarmentInvoiceStatus implements DomainEnum {
    NONE,      // 未开票
    PARTIAL,   // 部分开票
    FULL       // 全部开票
}