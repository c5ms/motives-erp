package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.framework.security.Subject;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "认证信息")
public class AuthenticationDto {
    @Schema(description = "用户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private AuthedUserDto user;

    @Schema(description = "主体信息", accessMode = Schema.AccessMode.READ_ONLY)
    private Subject subject;
}
