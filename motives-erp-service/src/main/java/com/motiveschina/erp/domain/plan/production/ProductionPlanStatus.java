package com.motiveschina.erp.domain.plan.production;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 生产状态
 */
public enum ProductionPlanStatus implements DomainEnum {
    /**
     * 待生产
     */
    PENDING,
    /**
     * 已生产
     */
    COMPLETED,
}
