package com.motiveschina.erp.domain.delivery.request;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum DeliveryRequestStatus implements DomainEnum {
    DRAFT,       // 草稿
    PENDING,     // 待受理
    ONGOING,     // 受理中（已纳入订舱）
    BOOKED,      // 已订舱
    CARGO_READY, // 已齐货
    SHIPPED,     // 已出运
    DELIVERED    // 已送达
}
