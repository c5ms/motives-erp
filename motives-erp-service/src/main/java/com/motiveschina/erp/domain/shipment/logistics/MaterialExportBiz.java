package com.motiveschina.erp.domain.shipment.logistics;

import com.motiveschina.erp.domain.core.model.BusinessMode;
import com.motiveschina.erp.framework.core.DomainEnum;

public enum MaterialExportBiz implements DomainEnum {
    MATERIAL_EXPORT_FOR_PRODUCTION,
    MATERIAL_EXPORT_FOR_SALE;

    public BusinessMode toBusinessMode() {
        return BusinessMode.valueOf(name());
    }
}
