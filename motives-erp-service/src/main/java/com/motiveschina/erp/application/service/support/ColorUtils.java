package com.motiveschina.erp.application.service.support;

import lombok.experimental.UtilityClass;
import org.apache.commons.lang3.StringUtils;

import java.util.regex.Pattern;

/**
 * 颜色工具类
 * 提供颜色相关的格式化、校验等功能
 */
@UtilityClass
public class ColorUtils {

    /**
     * 中文颜色字面值正则表达式
     * 允许中文字符、数字、字母、常见颜色相关字符
     */
    private static final Pattern CHINESE_COLOR_PATTERN = Pattern.compile("^[\\u4e00-\\u9fa5a-zA-Z0-9\\-\\s]+$");

    /**
     * 英文颜色字面值正则表达式
     * 允许字母、数字、连字符、空格
     */
    private static final Pattern ENGLISH_COLOR_PATTERN = Pattern.compile("^[a-zA-Z0-9\\-\\s]+$");

    /**
     * 颜色代码正则表达式
     * 允许字母、数字、连字符、下划线
     */
    private static final Pattern COLOR_CODE_PATTERN = Pattern.compile("^[a-zA-Z0-9\\-_]+$");

    /**
     * 将中文颜色字面值过滤非法字符，去掉所有空格
     * 
     * @param color 原始颜色字符串
     * @return 格式化后的颜色字符串，如果输入为空则返回null
     */
    public static String normalizeChineseColor(String color) {
        if (StringUtils.isBlank(color)) {
            return null;
        }
        return color.replaceAll("[^\\u4e00-\\u9fa5a-zA-Z0-9\\-]", "").trim();
    }

    /**
     * 校验是否符合中文颜色字面值格式
     * 
     * @param color 待校验的颜色字符串
     * @return true表示符合格式，false表示不符合格式
     */
    public static boolean isValidChineseColor(String color) {
        if (StringUtils.isBlank(color)) {
            return false;
        }
        return CHINESE_COLOR_PATTERN.matcher(color).matches();
    }

    /**
     * 将英文颜色字面值过滤非法字符，去掉所有空格
     * 
     * @param colorEn 原始英文颜色字符串
     * @return 格式化后的英文颜色字符串，如果输入为空则返回null
     */
    public static String normalizeEnglishColor(String colorEn) {
        if (StringUtils.isBlank(colorEn)) {
            return null;
        }
        return colorEn.replaceAll("[^a-zA-Z0-9\\-]", "").trim();
    }

    /**
     * 校验是否符合英文颜色字面值格式
     * 
     * @param colorEn 待校验的英文颜色字符串
     * @return true表示符合格式，false表示不符合格式
     */
    public static boolean isValidEnglishColor(String colorEn) {
        if (StringUtils.isBlank(colorEn)) {
            return false;
        }
        return ENGLISH_COLOR_PATTERN.matcher(colorEn).matches();
    }

    /**
     * 将颜色代码过滤非法字符，去掉所有空格
     * 
     * @param colorCode 原始颜色代码字符串
     * @return 格式化后的颜色代码字符串，如果输入为空则返回null
     */
    public static String normalizeColorCode(String colorCode) {
        if (StringUtils.isBlank(colorCode)) {
            return null;
        }
        return colorCode.replaceAll("[^a-zA-Z0-9\\-_]", "").trim();
    }

    /**
     * 校验是否符合颜色代码格式
     * 
     * @param colorCode 待校验的颜色代码字符串
     * @return true表示符合格式，false表示不符合格式
     */
    public static boolean isValidColorCode(String colorCode) {
        if (StringUtils.isBlank(colorCode)) {
            return false;
        }
        return COLOR_CODE_PATTERN.matcher(colorCode).matches();
    }
}
