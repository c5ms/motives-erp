package com.motiveschina.erp.framework.utils;

import cn.hutool.core.convert.NumberChineseFormatter;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import lombok.experimental.UtilityClass;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 金额工具类
 * <p>
 * 业务目的：
 * 1. 中文金额格式化（合同打印）
 * 2. 金额汇总（成本台账、支付请求）
 * 3. 金额舍入（统一计算精度）
 * <p>
 * 设计思想：
 * 普适性筛选 → 使用 hutool NumberUtil.nullToZero() / NumberUtil.round()
 * 组合场景封装 → sumAndScale() 减少重复代码
 * 精度统一 → roundMoney() 确保金额计算前统一舍入到2位
 */

@UtilityClass
public class AmountUtil {

    /**
     * 金额舍入（2位四舍五入）
     * <p>
     * 规则：所有金额在参与计算前，统一舍入到2位小数
     * </p>
     */
    public static BigDecimal roundMoney(BigDecimal value) {
        if (value == null) {
            return BigDecimal.ZERO.setScale(DomainConstants.CALCULATION_SCALE, RoundingMode.HALF_UP);
        }
        return value.setScale(DomainConstants.CALCULATION_SCALE, RoundingMode.HALF_UP);
    }

    /**
     * 汇率舍入（4位四舍五入）
     */
    public static BigDecimal roundExchangeRate(BigDecimal value) {
        if (value == null) {
            return BigDecimal.ZERO.setScale(DomainConstants.EXCHANGE_RATE_SCALE, RoundingMode.HALF_UP);
        }
        return value.setScale(DomainConstants.EXCHANGE_RATE_SCALE, RoundingMode.HALF_UP);
    }

    /**
     * 重量/体积舍入（4位四舍五入）
     */
    public static BigDecimal roundWeightVolume(BigDecimal value) {
        if (value == null) {
            return BigDecimal.ZERO.setScale(DomainConstants.WEIGHT_VOLUME_SCALE, RoundingMode.HALF_UP);
        }
        return value.setScale(DomainConstants.WEIGHT_VOLUME_SCALE, RoundingMode.HALF_UP);
    }

    public static String formatChinese(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) == 0) {
            return "零元整";
        }
        var scaledAmount = amount.setScale(2, RoundingMode.HALF_UP);
        return NumberChineseFormatter.format(scaledAmount.stripTrailingZeros(), true, true);
    }

}
