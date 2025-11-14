package com.motiveschina.erp.application.config;

import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import lombok.experimental.UtilityClass;

@UtilityClass
public final class SystemConstants {

    public final static ErrorCode ERROR_PASSWORD = SimpleErrorCode.of("ERROR_PASSWORD", "原密码不正确");
    public final static ErrorCode ERROR_USERNAME_EXISTS = SimpleErrorCode.of("ERROR_USERNAME_EXISTS", "用户名已存在");
    public final static ErrorCode ERROR_USER_NOT_EXIST = SimpleErrorCode.of("ERROR_USER_NOT_EXIST", "用户不存在");

}
