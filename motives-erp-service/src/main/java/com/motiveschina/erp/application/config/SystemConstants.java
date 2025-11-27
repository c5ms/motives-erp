package com.motiveschina.erp.application.config;

import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import lombok.experimental.UtilityClass;

@UtilityClass
public final class SystemConstants {

    public final static ErrorCode ERROR_USER_NOT_EXIST = SimpleErrorCode.of("ERROR_USER_NOT_EXIST", "用户不存在");
    public final static ErrorCode ERROR_CUSTOMER_NOT_EXIST = SimpleErrorCode.of("ERROR_CUSTOMER_NOT_EXIST", "客户不存在");
}
