package com.motiveschina.erp.framework.utils;

import cn.hutool.core.convert.NumberChineseFormatter;
import lombok.experimental.UtilityClass;

import java.math.BigDecimal;
import java.math.RoundingMode;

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