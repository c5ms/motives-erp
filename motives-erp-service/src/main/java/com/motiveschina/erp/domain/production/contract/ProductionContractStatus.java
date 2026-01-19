package com.motiveschina.erp.domain.production.contract;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum ProductionContractStatus implements DomainEnum {
    DRAFT,
    EFFECTIVE,
    REVOKED;
}
