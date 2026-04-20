package com.motiveschina.erp.domain.shared.constants;

import lombok.experimental.UtilityClass;

/**
 * 货币常量
 *
 * 定义系统支持的货币类型及相关判断方法。
 * 币种来源于字典配置，此处定义系统核心业务使用的固定币种。
 */
@UtilityClass
public final class Currency {

    public static final String CNY = "CNY";
    public static final String USD = "USD";

    public static boolean isRmb(String currency) {
        return CNY.equals(currency);
    }

    public static boolean isUsd(String currency) {
        return USD.equals(currency);
    }
}
