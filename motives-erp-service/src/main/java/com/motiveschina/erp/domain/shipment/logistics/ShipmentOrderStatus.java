package com.motiveschina.erp.domain.shipment.logistics;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum ShipmentOrderStatus implements DomainEnum {
    DRAFT,
    BOOKING,
    BOOKED,
    SHIPPED;

    public Boolean isDraft() {
        return this == DRAFT;
    }

    public Boolean isPendingBooking() {
        return this == BOOKING;
    }

    public Boolean isBooked() {
        return this == BOOKED;
    }

    public Boolean isShipped() {
        return this == SHIPPED;
    }
}
