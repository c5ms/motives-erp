package com.motiveschina.erp.domain.shared.enums;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 合作伙伴状态枚举
 */
@Getter
@AllArgsConstructor
public enum PartnerStatus implements DomainEnum {

    DRAFT("DRAFT", "草稿", false, true),
    ENABLED("ENABLED", "已启用", true, false);

    private final String code;
    private final String label;
    private final boolean executable;
    private final boolean deletable;
}
