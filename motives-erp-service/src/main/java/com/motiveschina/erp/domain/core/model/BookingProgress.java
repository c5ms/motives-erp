package com.motiveschina.erp.domain.core.model;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum BookingProgress implements DomainEnum {
    NONE("未订舱"),
    PENDING("待订舱"),
    WAREHOUSE_ARRANGING("待进仓"),
    WAREHOUSED("已进仓"),
    COMPLETED("已完成");

    private final String label;

}
