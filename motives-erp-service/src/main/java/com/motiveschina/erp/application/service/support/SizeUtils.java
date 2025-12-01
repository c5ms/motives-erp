package com.motiveschina.erp.application.service.support;

import lombok.experimental.UtilityClass;
import org.apache.commons.lang3.StringUtils;

import java.util.regex.Pattern;

/**
 * 尺码工具类
 * 提供尺码相关的格式化、校验等功能
 */
@UtilityClass
public class SizeUtils {

    /**
     * 尺码正则表达式
     * 允许中文字符、数字、字母、连字符、空格
     */
    private static final Pattern SIZE_PATTERN = Pattern.compile("^[\\u4e00-\\u9fa5a-zA-Z0-9\\-\\s]+$");

    /**
     * 将尺码过滤非法字符，去掉所有空格
     * 
     * @param size 原始尺码字符串
     * @return 格式化后的尺码字符串，如果输入为空则返回null
     */
    public static String normalizeSize(String size) {
        if (StringUtils.isBlank(size)) {
            return null;
        }
        return size.replaceAll("[^\\u4e00-\\u9fa5a-zA-Z0-9\\-]", "").trim();
    }

    /**
     * 校验是否符合尺码格式
     * 
     * @param size 待校验的尺码字符串
     * @return true表示符合格式，false表示不符合格式
     */
    public static boolean isValidSize(String size) {
        if (StringUtils.isBlank(size)) {
            return false;
        }
        return SIZE_PATTERN.matcher(size).matches();
    }

    /**
     * 规范化并转换为大写尺码
     * 先过滤非法字符和空格，然后转换为大写
     * 
     * @param size 原始尺码字符串
     * @return 格式化并转换为大写后的尺码字符串，如果输入为空则返回null
     */
    public static String normalizeAndUpperCase(String size) {
        if (StringUtils.isBlank(size)) {
            return null;
        }
        String normalized = normalizeSize(size);
        if (normalized == null) {
            return null;
        }
        return normalized.toUpperCase();
    }
}

