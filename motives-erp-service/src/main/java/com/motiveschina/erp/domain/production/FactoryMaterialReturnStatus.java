package com.motiveschina.erp.domain.production;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 工厂核料单状态
 */
public enum FactoryMaterialReturnStatus implements DomainEnum {
    DRAFT,
    EFFECTIVE,
    REVOKED;
}

