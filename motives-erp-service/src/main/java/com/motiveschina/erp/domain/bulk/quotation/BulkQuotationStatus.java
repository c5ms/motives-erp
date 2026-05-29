package com.motiveschina.erp.domain.bulk.quotation;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum BulkQuotationStatus implements DomainEnum {
    DRAFT,
    REVIEW,
    EFFECTIVE,
    REFUSE,
    REVOKED
}
