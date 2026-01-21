package com.motiveschina.erp.application.config;

import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import lombok.experimental.UtilityClass;

@UtilityClass
public final class SystemConstants {

    // 认证类型 - 钉钉用户
    public final static String PRINCIPAL_DING_USER = "DING_USER ";

    // 用户
    public final static ErrorCode ERROR_USER_NOT_EXIST = SimpleErrorCode.of("ERROR_USER_NOT_EXIST", "用户不存在");

    // 认证
    public final static ErrorCode ERROR_DING_LOGIN_ERROR = SimpleErrorCode.of("DING_LOGIN_ERROR", "钉钉登录失败");

    // 业务字典
    public final static String DICTIONARY_CURRENCY = "Currency";
    public final static String DICTIONARY_PAYMENT_METHOD = "PaymentMethod";
    public final static String DICTIONARY_FEE_TYPE = "FeeType";
    public final static String DICTIONARY_INCOTERMS = "Incoterms";
    public final static String DICTIONARY_MATERIAL_UNIT = "MaterialUnit";


    //CacheStore
    public final static String CACHE_BIZ_DICTIONARY = "CACHE_BIZ_DICTIONARY";


    // 美元
    public final static String CURRENCY_USD = "USD";

    // 中国
    public final static String COUNTRY_CN = "CN";

}
