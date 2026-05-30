package com.motiveschina.erp.domain.shipment.logistics;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 出运订舱单状态
 * 定位：领域层枚举
 */
public enum ShipmentBookingStatus implements DomainEnum {
    /**
     * 草稿
     */
    DRAFT,
    /**
     * 待订舱
     */
    PENDING,
    /**
     * 待进仓
     */
    WAREHOUSE_ARRANGING,
    /**
     * 已进仓
     */
    WAREHOUSED,
    /**
     * 已完成
     */
    COMPLETED;

    public boolean isDraft() {
        return this == DRAFT;
    }

    public boolean isPending() {
        return this == PENDING;
    }

    public boolean isWarehouseArranging() {
        return this == WAREHOUSE_ARRANGING;
    }

    public boolean isWarehoused() {
        return this == WAREHOUSED;
    }

    public boolean isCompleted() {
        return this == COMPLETED;
    }
}