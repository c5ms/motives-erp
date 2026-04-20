package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 功能角色 DTO。
 */
@Data
@Schema(description = "功能角色")
public class RoleDto {
    private Long id;

    @Schema(description = "角色名称（显示用）")
    private String name;

    @Schema(description = "权限 code 列表，与 Permissions 常量一致")
    private List<String> permissions;
}