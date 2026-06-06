package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;
import java.util.Set;

/**
 * 认证用户信息 DTO。
 */
@Data
@Schema(description = "认证用户信息")
public class AuthedUserDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "姓名")
    private String nick;

    @Schema(description = "用户头像")
    private String avatar;

    @Schema(description = "部门ID")
    private Long departmentId;

    @Schema(description = "部门名称")
    private String departmentName;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "手机号")
    private String mobile;

    @Schema(description = "采购岗位ID列表")
    private List<Long> purchasePositionIds;

    @Schema(description = "功能权限列表")
    private Set<String> permissions;

    @Schema(description = "是否匿名用户")
    private boolean anonymous;

    @Schema(description = "当前登录的系统组织架构编号")
    private String deptCode;

    @Schema(description = "用户被授权的系统组织架构编号集合")
    private Set<String> deptScope;

    @Schema(description = "是否是协同账号")
    private boolean collaborator;

    @Schema(description = "合作方ID")
    private Long partnerId;

    @Schema(description = "合作方类型")
    private String partnerType;

    @Schema(description = "合作方名称")
    private String partnerName;
}