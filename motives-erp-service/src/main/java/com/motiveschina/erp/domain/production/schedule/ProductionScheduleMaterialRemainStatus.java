package com.motiveschina.erp.domain.production.schedule;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 生产需求核料状态状态
 */
public enum ProductionScheduleMaterialRemainStatus implements DomainEnum {
    PENDING,
    DRAFT,
    EFFECTIVE;
}

