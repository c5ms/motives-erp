package com.motiveschina.erp.domain.shipment.logistics;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 出运单状态
 * 定位：领域层枚举
 */
public enum ShipmentOrderStatus implements DomainEnum {
    /**
     * 草稿
     */
    DRAFT,
    /**
     * 生效
     */
    EFFECTIVE,
    /**
     * 已完成
     */
    COMPLETED;

    public boolean isDraft() {
        return this == DRAFT;
    }

    public boolean isEffective() {
        return this == EFFECTIVE;
    }

    public boolean isCompleted() {
        return this == COMPLETED;
    }
}