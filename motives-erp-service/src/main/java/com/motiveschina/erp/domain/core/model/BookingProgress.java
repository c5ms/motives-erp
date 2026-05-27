package com.motiveschina.erp.domain.core.model;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum BookingProgress implements DomainEnum {
    NONE("未订舱"),
    PENDING("待订舱"),
    BOOKING("订舱中"),
    BOOKED("已订舱");

    private final String label;

}
