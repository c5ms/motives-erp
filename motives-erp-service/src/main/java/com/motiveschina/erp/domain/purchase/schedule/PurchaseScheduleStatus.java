package com.motiveschina.erp.domain.purchase.schedule;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 物料采购计划状态
 */
public enum PurchaseScheduleStatus implements DomainEnum {
    CONTRACT_PENDING,
    CONTRACT_DRAFT,
    CONTRACT_EFFECTIVE
}

