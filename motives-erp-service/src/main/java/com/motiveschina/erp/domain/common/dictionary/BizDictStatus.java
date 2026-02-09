package com.motiveschina.erp.domain.common.dictionary;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum BizDictStatus implements DomainEnum {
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
