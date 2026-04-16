package com.motiveschina.erp.domain.sys.user;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PurchaseRoleStatus {

    DRAFT("草稿"),
    ENABLED("启用"),
    DISABLED("禁用");

    private final String label;
}
