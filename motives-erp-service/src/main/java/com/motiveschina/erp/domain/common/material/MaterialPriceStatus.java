package com.motiveschina.erp.domain.common.material;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum MaterialPriceStatus implements DomainEnum {
    /**
     * 草稿
     */
    DRAFT,
    /**
     * 生效
     */
    ENABLED,
    /**
     * 禁用
     */
    DISABLED;
}
