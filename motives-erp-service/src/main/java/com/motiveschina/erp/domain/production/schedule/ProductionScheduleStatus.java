package com.motiveschina.erp.domain.production.schedule;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 生产排产状态
 */
public enum ProductionScheduleStatus implements DomainEnum {
    CONTRACT_PENDING,
    CONTRACT_DRAFT,
    CONTRACT_EFFECTIVE
}
