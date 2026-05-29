package com.motiveschina.erp.domain.bulk.budget;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum BulkBudgetStatus implements DomainEnum {
    DRAFT,
    REVIEW,
    EFFECTIVE,
    REFUSE,
    REVOKED
}
