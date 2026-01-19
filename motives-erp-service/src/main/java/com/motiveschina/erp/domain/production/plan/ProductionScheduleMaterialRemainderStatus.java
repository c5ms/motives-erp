package com.motiveschina.erp.domain.production.plan;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 生产计划核料状态状态
 */
public enum ProductionScheduleMaterialRemainderStatus implements DomainEnum {
    PENDING,
    DRAFT,
    EFFECTIVE;
}

