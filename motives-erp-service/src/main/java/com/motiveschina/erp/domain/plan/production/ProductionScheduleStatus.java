package com.motiveschina.erp.domain.plan.production;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 排产状态
 */
public enum ProductionScheduleStatus implements DomainEnum {
    /**
     * 待排产
     */
    PENDING,
    /**
     * 已排产
     */
    COMPLETED,
}
