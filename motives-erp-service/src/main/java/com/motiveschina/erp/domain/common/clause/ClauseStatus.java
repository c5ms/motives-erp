package com.motiveschina.erp.domain.common.clause;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum ClauseStatus implements DomainEnum {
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
