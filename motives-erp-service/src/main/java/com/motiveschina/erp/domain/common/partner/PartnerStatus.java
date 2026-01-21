package com.motiveschina.erp.domain.common.partner;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum PartnerStatus implements DomainEnum {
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
