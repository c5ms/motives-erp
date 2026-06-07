package com.motiveschina.erp.domain.shipment.logistics;

import com.motiveschina.erp.domain.core.model.BusinessMode;
import com.motiveschina.erp.framework.core.DomainEnum;

public enum BulkShipmentBiz implements DomainEnum {
    OVERSEAS_BULK_DELIVERY,
    DOMESTIC_BULK_EXPORT;

    public BusinessMode toBusinessMode() {
        return BusinessMode.valueOf(name());
    }
}
