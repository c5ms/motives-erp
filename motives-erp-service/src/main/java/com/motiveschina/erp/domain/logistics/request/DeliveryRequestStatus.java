package com.motiveschina.erp.domain.logistics.request;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum DeliveryRequestStatus implements DomainEnum {
    PENDING,    // 待受理
    ONGOING,   // 受理中
    DELIVERED;  // 已运达
}
