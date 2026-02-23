package com.motiveschina.erp.domain.bulk.material;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum BulkBomStatus implements DomainEnum {
    /**
     * 草稿
     */
    DRAFT,
    /**
     * 已生效
     */
    EFFECTIVE,
    /**
     * 已结束
     */
    CLOSED
}
