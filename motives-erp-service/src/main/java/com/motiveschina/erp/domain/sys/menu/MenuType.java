package com.motiveschina.erp.domain.sys.menu;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 菜单类型枚举。
 */
@Getter
@RequiredArgsConstructor
public enum MenuType {

    /**
     * 菜单项。
     * 显示在侧边栏，有路由路径和组件。
     */
    MENU("菜单项"),

    /**
     * 按钮权限。
     * 不显示在侧边栏，只提供权限码用于按钮控制。
     */
    BUTTON("按钮权限");

    private final String label;
}