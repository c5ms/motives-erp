package com.motiveschina.erp.application.common;

import lombok.experimental.UtilityClass;

import java.util.Set;

/**
 * 系统级常量
 * <p>
 * 按功能模块分组：认证、字典、缓存、费用分类、文件管理
 */
@UtilityClass
public final class SystemConstants {

    // ========== 认证常量 ==========

    public final static String PRINCIPAL_DING_USER = "DING_USER";

    // ========== 业务字典类型 ==========

    public final static String DICTIONARY_CURRENCY = "Currency";
    public final static String DICTIONARY_PAYMENT_METHOD = "PaymentMethod";
    public final static String DICTIONARY_FEE_TYPE = "FeeType";
    public final static String DICTIONARY_INCOTERMS = "Incoterms";
    public final static String DICTIONARY_MATERIAL_UNIT = "MaterialUnit";

    // ========== 缓存 ==========

    public final static String CACHE_BIZ_DICTIONARY = "CACHE_BIZ_DICTIONARY";

    // ========== 费用分类 ==========

    public final static String FEE_TYPE_CATE_FREIGHT = "FREIGHT";
    public final static String FEE_TYPE_CATE_ORIGIN_PORT = "ORIGIN_PORT_FEE";
    public final static String FEE_TYPE_CATE_DEST_PORT = "DEST_PORT_FEE";

    // ========== 文件管理常量 ==========

    public final static long FILE_MAX_SIZE = 100 * 1024 * 1024;

    public final static Set<String> FILE_ALLOWED_EXTENSIONS = Set.of(
        "jpg", "jpeg", "png", "gif", "bmp", "webp",
        "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx",
        "txt", "csv", "zip", "rar", "7z",
        "mp4", "avi", "mov", "wmv", "sql"
    );

    public final static String FILE_CATEGORY_CONTRACT_PRODUCTION = "CONTRACT_PRODUCTION";
    public final static String FILE_CATEGORY_CONTRACT_PURCHASE = "CONTRACT_PURCHASE";
    public final static String FILE_CATEGORY_CUSTOMS_EML = "CUSTOMS_EML";

}
