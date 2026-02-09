package com.motiveschina.erp.domain.material.prepare;

import com.motiveschina.erp.framework.core.DomainEnum;


public enum MaterialPrepOrderStatus implements DomainEnum {
    /**
     * 草稿
     */
    DRAFT,
    /**
     * 已生效
     */
    EFFECTIVE;
}
