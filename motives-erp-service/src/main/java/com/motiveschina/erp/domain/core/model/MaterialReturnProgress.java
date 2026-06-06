package com.motiveschina.erp.domain.core.model;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum MaterialReturnProgress implements DomainEnum {
    NONE("未核料"),
    PENDING("核料中"),
    COMPLETED("已核料");

    private final String label;
}
