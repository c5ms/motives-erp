package com.motiveschina.erp.domain.plan.material;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 物料计划状态
 */
public enum MaterialScheduleStatus implements DomainEnum {
    CONTRACT_PENDING,
    CONTRACT_DRAFT,
    CONTRACT_EFFECTIVE;
}

