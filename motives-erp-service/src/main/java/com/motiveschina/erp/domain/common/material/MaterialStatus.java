package com.motiveschina.erp.domain.common.material;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum MaterialStatus implements DomainEnum {

    DRAFT("DRAFT", "草稿"),
    ENABLED("ENABLED", "已启用"),
    DISABLED("DISABLED", "已禁用");

    private final String code;
    private final String label;
}
