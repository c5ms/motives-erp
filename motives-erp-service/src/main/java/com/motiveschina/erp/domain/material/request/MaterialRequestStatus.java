package com.motiveschina.erp.domain.material.request;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum MaterialRequestStatus implements DomainEnum {
    /**
     * 已生效
     */
    EFFECTIVE,
    /**
     * 已无效
     */
    INVALID;
}

