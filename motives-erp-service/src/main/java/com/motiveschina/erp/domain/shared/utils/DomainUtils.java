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
}
