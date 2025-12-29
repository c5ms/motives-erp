package com.motiveschina.erp.domain.plan.production;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 生产计划合同状态
 */
public enum ProductionScheduleContractStatus implements DomainEnum {
    PENDING,
    DRAFT,
    EFFECTIVE;
}

