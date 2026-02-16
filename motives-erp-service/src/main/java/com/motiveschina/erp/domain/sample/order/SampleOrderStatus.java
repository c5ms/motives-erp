package com.motiveschina.erp.domain.sample.order;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum SampleOrderStatus implements DomainEnum {
    DRAFT,
    DEVELOPING,
    PENDING_SHIPMENT,
    SHIPPED,
    PENDING_CONFIRM,
    NEED_REVISION,
    COMPLETED,
    CANCELLED
}
