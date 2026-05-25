package com.motiveschina.erp.domain.inventory.stock;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.Getter;

/**
 * 库存类型 - 按业务用途分类
 */
@Getter
public enum StockType implements DomainEnum {
    /**
     * 普通物料（备料采购入库等）
     */
    NORMAL_MATERIAL,
    /**
     * 余料物料（生产余料结转）
     */
    LEFTOVER_MATERIAL,
    /**
     * 成衣
     */
    NORMAL_GARMENT,
    /**
     * 样衣
     */
    SAMPLE_GARMENT,
    /**
     * 样料
     */
    SAMPLE_MATERIAL,
}
