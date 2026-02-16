package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "登录结果")
public class LoginResult {
    @Schema(description = "是否成功", accessMode = Schema.AccessMode.READ_ONLY)
    private boolean ok;

    public static LoginResult ok() {
        return new LoginResult().setOk(true);
    }

    public static LoginResult ng() {
        return new LoginResult().setOk(false);
    }
}
