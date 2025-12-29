package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "用户")
public class UserDto {
    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本号", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @NotBlank(message = "用户名不能为空")
    @Size(max = 50, message = "用户名长度不能超过50")
    @Schema(description = "用户名")
    private String username;

    @NotBlank(message = "姓名不能为空")
    @Size(max = 100, message = "姓名长度不能超过100")
    @Schema(description = "姓名")
    private String realName;

    @Size(max = 100, message = "邮箱长度不能超过100")
    @Schema(description = "邮箱")
    private String email;

    @Size(max = 20, message = "手机号长度不能超过20")
    @Schema(description = "手机号")
    private String mobile;

    @NotNull(message = "部门ID不能为空")
    @Schema(description = "部门ID")
    private Long departmentId;

    @Builder.Default
    @Schema(description = "是否启用")
    private Boolean enabled = true;

    @Schema(description = "最后登录时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime lastLoginTime;

    @Schema(description = "角色列表")
    private List<String> roles;
}
