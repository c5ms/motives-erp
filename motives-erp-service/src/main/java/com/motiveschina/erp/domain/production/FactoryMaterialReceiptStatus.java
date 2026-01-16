package com.motiveschina.erp.domain.production;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 工厂收料单状态
 */
public enum FactoryMaterialReceiptStatus implements DomainEnum {
    DRAFT,
    EFFECTIVE,
    REVOKED;
}

