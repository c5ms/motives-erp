package com.motiveschina.erp.domain.bulk.cost;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum BulkCostStatus implements DomainEnum {
    DRAFT,
    REVIEW,
    EFFECTIVE,
    REFUSE,
    CANCELLED
}
