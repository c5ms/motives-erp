package com.motiveschina.erp.domain.develop.production;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 打样排产状态
 */
public enum SampleProductionScheduleStatus implements DomainEnum {
    PENDING,
    SCHEDULED,
    COMPLETED
}
