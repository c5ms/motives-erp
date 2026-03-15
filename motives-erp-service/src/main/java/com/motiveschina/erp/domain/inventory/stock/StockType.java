package com.motiveschina.erp.domain.inventory.stock;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 库存类型 - 按业务用途分类
 */
@Getter
@AllArgsConstructor
public enum StockType implements DomainEnum {
    /**
     * 客户备料
     */
    CUSTOMER_PREPARE_MATERIAL,
    /**
     * 自主备料
     */
    INTERNAL_PREPARE_MATERIAL,
    /**
     * 大货物料
     */
    BULK_MATERIAL,
    /**
     * 大货余料
     */
    BULK_LEFTOVER,
    /**
     * 成衣
     */
    GARMENT,
    /**
     * 样衣
     */
    SAMPLE_GARMENT,
    /**
     * 样料
     */
    SAMPLE_MATERIAL,
}
