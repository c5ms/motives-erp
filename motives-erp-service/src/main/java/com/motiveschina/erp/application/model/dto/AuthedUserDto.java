package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "认证用户信息")
public class AuthedUserDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "用户头像")
    private String avatar;

    @Schema(description = "部门ID")
    private Long departmentId;

    @Schema(description = "部门名称")
    private String departmentName;

    @Schema(description = "姓名")
    private String nick;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "手机号")
    private String mobile;

    @Schema(description = "采购角色ID列表")
    private List<Long> purchaseRoleIds;

    @Schema(description = "采购角色列表")
    private List<PurchaseRoleDto> purchaseRoles;

}
