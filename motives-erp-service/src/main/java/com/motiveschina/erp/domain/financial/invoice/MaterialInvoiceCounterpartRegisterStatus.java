package com.motiveschina.erp.domain.financial.invoice;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 物料发票对开登记单状态
 * <p>
 * 用于标记对开登记单的业务状态
 * </p>
 */
public enum MaterialInvoiceCounterpartRegisterStatus implements DomainEnum {
    DRAFT,     // 草稿
    EFFECTIVE, // 已生效
    CANCELLED  // 已撤销
}
