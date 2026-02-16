package com.motiveschina.erp.domain.sys.material;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum MaterialStatus implements DomainEnum {
    /**
     * 草稿
     */
    DRAFT,
    /**
     * 已启用
     */
    ENABLED,
    /**
     * 已禁用
     */
    DISABLED;
}
