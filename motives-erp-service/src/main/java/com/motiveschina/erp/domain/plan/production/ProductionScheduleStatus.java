package com.motiveschina.erp.domain.plan.production;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum ProductionScheduleStatus implements DomainEnum {
    DRAFT,
    SUBMITTED,
    EFFECTIVE,
    CANCELLED;
}
