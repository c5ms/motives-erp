package com.motiveschina.erp.domain.delivery.request;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum DeliveryRequestStatus implements DomainEnum {
    DRAFT,       // 草稿
    PENDING,     // 待受理
    ONGOING,     // 受理中
    COMPLETED,   // 已完成
}
