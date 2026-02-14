package com.motiveschina.erp.domain.production.material;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum ProductionMaterialReceiptStatus implements DomainEnum {
    DRAFT,
    EFFECTIVE,
    CANCELED;
}
