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
     * 已提交
     */
    SUBMITTED,
    /**
     * 订舱中
     */
    BOOKING,
    /**
     * 已订舱
     */
    BOOKED;

    public boolean isDraft() {
        return this == DRAFT;
    }

    public boolean isSubmitted() {
        return this == SUBMITTED;
    }

    public boolean isBooking() {
        return this == BOOKING;
    }

    public boolean isBooked() {
        return this == BOOKED;
    }
}