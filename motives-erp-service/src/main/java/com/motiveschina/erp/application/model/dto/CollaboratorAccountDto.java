package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.sys.collaborator.CollaboratorAccountStatus;
import com.motiveschina.erp.domain.core.model.PartnerType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "协同账号")
public class CollaboratorAccountDto {

    @Schema(description = "ID")
    private Long id;

    @NotNull(message = "合作方ID不能为空")
    @Schema(description = "合作方ID")
    private Long partnerId;

    @NotNull(message = "合作方类型不能为空")
    @Schema(description = "合作方类型")
    private PartnerType partnerType;

    @Schema(description = "合作方名称")
    private String partnerName;

    @NotBlank(message = "用户名不能为空")
    @Size(max = 100, message = "用户名长度不能超过100个字符")
    @Schema(description = "用户名")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度必须在6-20个字符之间")
    @Schema(description = "密码", accessMode = Schema.AccessMode.WRITE_ONLY)
    private String password;

    @Schema(description = "状态")
    private CollaboratorAccountStatus status;
}
