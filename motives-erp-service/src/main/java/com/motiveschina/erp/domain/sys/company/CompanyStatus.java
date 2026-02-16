package com.motiveschina.erp.domain.sys.company;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum CompanyStatus implements DomainEnum {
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
