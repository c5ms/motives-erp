package com.motiveschina.erp.domain.production.schedule;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 生产需求合同状态
 */
public enum ProductionScheduleContractStatus implements DomainEnum {
    PENDING,
    DRAFT,
    EFFECTIVE;
}

