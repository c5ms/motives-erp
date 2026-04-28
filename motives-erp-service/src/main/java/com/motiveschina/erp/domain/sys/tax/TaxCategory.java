package com.motiveschina.erp.domain.sys.tax;

/**
 * 税种类型枚举。
 * <p>
 * 区分基础税率（每国家只有一个）和附加税率（每国家可有多个）。
 * </p>
 */
public enum TaxCategory {

    /**
     * 基础税率（如关税）
     */
    BASE,

    /**
     * 附加税率（如增值税、消费税）
     */
    ADDITIONAL
}