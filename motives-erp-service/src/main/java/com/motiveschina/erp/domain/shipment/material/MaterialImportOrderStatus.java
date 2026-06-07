package com.motiveschina.erp.domain.shipment.material;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 进口单状态
 * 定位：领域层核心枚举
 */
public enum MaterialImportOrderStatus implements DomainEnum {
    DRAFT,
    SUBMITTED,
    COMPLETED;

    public boolean isDraft() {
        return this == DRAFT;
    }

    public boolean isSubmitted() {
        return this == SUBMITTED;
    }

    public boolean isCompleted() {
        return this == COMPLETED;
    }
}
