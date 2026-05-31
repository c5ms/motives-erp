package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.sys.menu.MenuStatus;
import com.motiveschina.erp.domain.sys.menu.MenuType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 菜单 DTO。
 */
@Data
@Schema(description = "菜单")
public class MenuDto {

    private Long id;

    @Schema(description = "父菜单ID，NULL表示顶级菜单")
    private Long parentId;

    @Schema(description = "菜单名称")
    private String name;

    @Schema(description = "路由路径")
    private String path;

    @Schema(description = "组件标识")
    private String component;

    @Schema(description = "排序号")
    private Integer sortOrder;

    @Schema(description = "菜单类型：MENU-菜单项，BUTTON-按钮权限")
    private MenuType type;

    @Schema(description = "权限码，逗号分隔")
    private String perms;

    @Schema(description = "状态：ACTIVE-启用，DISABLED-禁用")
    private MenuStatus status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "子菜单列表")
    private List<MenuDto> children;
}