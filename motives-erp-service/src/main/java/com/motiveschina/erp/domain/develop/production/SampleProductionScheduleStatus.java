package com.motiveschina.erp.domain.develop.production;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 打样排产状态
 */
public enum SampleProductionScheduleStatus implements DomainEnum {
    PENDING,       // 待排产
    SCHEDULED,     // 已排产
    RECEIVING,     // 收料中
    RECEIVED,      // 已收料
    IN_PRODUCTION, // 生产中
    QUALITY_CHECK, // 质检中
    COMPLETED      // 已完成
}
