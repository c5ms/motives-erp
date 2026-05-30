package com.motiveschina.erp.domain.sys.user.position;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 采购岗位状态枚举。
 * 定义岗位的生命周期状态。
 */
@Getter
@AllArgsConstructor
public enum PurchasePositionStatus {

    DRAFT("草稿"),
    ENABLED("启用"),
    DISABLED("禁用");

    private final String label;
}