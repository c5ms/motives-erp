package com.motiveschina.erp.domain.shared.utils;

import lombok.experimental.UtilityClass;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;

@UtilityClass
public class DomainUtils {

    public static String normalizeColor(String color) {
        color = normalizeBlank(color);
        return color;
    }

    public static String normalizeSize(String size) {
        size = normalizeBlank(size);
        return size;
    }

    public static String normalizeBlank(String size) {
        if (StringUtils.isBlank(size)) {
            return "";
        }
        return size.replaceAll("\\s+", " ").trim();
    }

    @Deprecated
    public static BigDecimal calculateDemandQuantity(Integer productQty, BigDecimal consumption, BigDecimal lossRate) {
        if (productQty == null || productQty <= 0) {
            return BigDecimal.ZERO;
        }
        if (consumption == null || consumption.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        var productQuantity = BigDecimal.valueOf(productQty);
        var baseDemand = productQuantity.multiply(consumption);

        if (lossRate == null || lossRate.compareTo(BigDecimal.ZERO) <= 0) {
            return baseDemand;
        }

        var lossRateDecimal = lossRate.divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        var lossMultiplier = BigDecimal.ONE.add(lossRateDecimal);
        return baseDemand.multiply(lossMultiplier);
    }
}
