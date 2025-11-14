package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "登录结果")
public class LoginResult {
    @Schema(description = "是否成功", accessMode = Schema.AccessMode.READ_ONLY)
    private boolean ok;

    public static LoginResult ok() {
        return LoginResult.builder().ok(true).build();
    }

    public static LoginResult ng() {
        return LoginResult.builder().ok(false).build();
    }
}
