package com.motiveschina.erp.domain.logistics.order;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum DeliveryOrderStatus implements DomainEnum {
    DRAFT,       // 草稿
    EFFECTIVE,   // 已生效
    BOOKED,      // 已订舱
    CARGO_READY, // 已齐货
    SHIPPED,     // 已出运
    DELIVERED;   // 已送达
}
