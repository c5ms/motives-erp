package com.motiveschina.erp.domain.sys.menu;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

/**
 * 系统菜单实体。
 * 定义前端菜单结构和权限控制点。
 * 支持树形结构（通过 parentId 自关联）。
 * <p>
 * 核心概念：
 * - MENU 类型：菜单项，显示在侧边栏，有路由路径
 * - BUTTON 类型：按钮权限，不显示在侧边栏，只提供权限码
 * - perms 字段：权限码，逗号分隔多个权限
 */
@Entity
@Table(name = "sys_menu")
@Getter
@Setter
@FieldNameConstants
public class Menu extends AbstractDomainRoot {

    /**
     * 父菜单ID。
     * NULL 表示顶级菜单（分组）。
     */
    @Column(name = "parent_id")
    private Long parentId;

    /**
     * 菜单名称，显示在侧边栏。
     * 如"订单列表"、"用户管理"。
     */
    @Column(name = "name", length = 50, nullable = false)
    private String name;

    /**
     * 路由路径，前端路由使用。
     * 如"/order/list"。
     * BUTTON 类型此字段为空。
     */
    @Column(name = "path", length = 200)
    private String path;

    /**
     * 组件标识，前端映射组件使用。
     * 如"order/List"。
     * 前端通过 componentMap 映射到实际组件。
     * BUTTON 类型此字段为空。
     */
    @Column(name = "component", length = 100)
    private String component;

    /**
     * 排序号，同级菜单按此排序。
     */
    @Column(name = "sort_order")
    private Integer sortOrder;

    /**
     * 菜单类型。
     * MENU：菜单项，显示在侧边栏
     * BUTTON：按钮权限，不显示，只提供权限码
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "type", length = 20, nullable = false)
    private MenuType type;

    /**
     * 权限码，逗号分隔多个权限。
     * 如"order:view,order:list"。
     * 前端根据此字段判断菜单/按钮是否显示。
     * 后端接口根据此字段校验权限。
     */
    @Column(name = "perms", length = 200)
    private String perms;

    /**
     * 菜单状态。
     * ACTIVE：启用
     * DISABLED：禁用，不显示也不授权
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false)
    private MenuStatus status;

    /**
     * 备注，用于记录菜单用途。
     */
    @Column(name = "remark", length = 500)
    private String remark;
}