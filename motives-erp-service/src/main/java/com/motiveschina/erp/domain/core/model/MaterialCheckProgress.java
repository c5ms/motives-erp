package com.motiveschina.erp.domain.core.model;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum MaterialCheckProgress implements DomainEnum {
    // 待核料
    PENDING("待核料"),
    // 核料中
    ONGOING("核料中"),
    // 已核料
    COMPLETED("已核料");

    private final String label;
}