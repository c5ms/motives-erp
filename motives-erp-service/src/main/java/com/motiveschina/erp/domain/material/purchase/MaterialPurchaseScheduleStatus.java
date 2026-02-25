package com.motiveschina.erp.domain.material.purchase;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 物料采购计划状态
 */
public enum MaterialPurchaseScheduleStatus implements DomainEnum {
    CONTRACT_PENDING,
    CONTRACT_DRAFT,
    CONTRACT_EFFECTIVE
}

