package com.motiveschina.erp.framework.utils;

import cn.hutool.core.convert.NumberChineseFormatter;
import lombok.experimental.UtilityClass;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 金额工具类
 * <p>
 * 业务目的：
 * 1. 中文金额格式化（合同打印）
 * 2. 金额汇总（成本台账、支付请求）
 * <p>
 * 设计思想：
 * 普适性筛选 → 使用 hutool NumberUtil.nullToZero() / NumberUtil.round()
 * 组合场景封装 → sumAndScale() 减少重复代码
 */

@UtilityClass
public class AmountUtil {

    public static String formatChinese(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) == 0) {
            return "零元整";
        }
        var scaledAmount = amount.setScale(2, RoundingMode.HALF_UP);
        return NumberChineseFormatter.format(scaledAmount.stripTrailingZeros(), true, true);
    }

}
