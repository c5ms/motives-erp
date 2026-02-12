package com.motiveschina.erp.domain.production.material;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum ProductionMaterialReturnStatus implements DomainEnum {
    PENDING,
    COMPLETED,
    CANCELED;
}
