package com.motiveschina.erp.domain.sys.menu;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 菜单状态枚举。
 */
@Getter
@RequiredArgsConstructor
public enum MenuStatus {

    /**
     * 启用。
     * 菜单正常显示和授权。
     */
    ACTIVE("启用"),

    /**
     * 禁用。
     * 菜单不显示，也不参与授权。
     */
    DISABLED("禁用");

    private final String label;
}