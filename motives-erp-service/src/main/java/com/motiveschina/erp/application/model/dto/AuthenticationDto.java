package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.framework.security.UserDetails;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "认证信息")
public class AuthenticationDto {
    @Schema(description = "用户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private AuthedUserDto user;

    @Schema(description = "用户详情", accessMode = Schema.AccessMode.READ_ONLY)
    private UserDetails userDetails;
}
