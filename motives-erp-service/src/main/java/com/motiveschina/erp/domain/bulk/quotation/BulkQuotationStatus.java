package com.motiveschina.erp.domain.bulk.quotation;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum BulkQuotationStatus implements DomainEnum {
    /**
     * 草稿
     */
    DRAFT,
    /**
     * 已生效
     */
    EFFECTIVE;
}
