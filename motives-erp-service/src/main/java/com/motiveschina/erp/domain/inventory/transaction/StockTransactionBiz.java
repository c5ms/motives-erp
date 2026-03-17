package com.motiveschina.erp.domain.inventory.transaction;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 库存变动操作类型
 */
@Getter
@AllArgsConstructor
public enum StockTransactionBiz implements DomainEnum {
    // ========== 采购相关 ==========
    /**
     * 采购收料
     */
    MATERIAL_PURCHASE_RECEIPT,
    /**
     * 采购退料
     */
    MATERIAL_PURCHASE_RETURN,
    /**
     * 采购调拨
     */
    MATERIAL_TRANSFER,

    // ========== 盘点 ==========
    /**
     * 盘点
     */
    COLLATE,

    // ========== 样衣 ==========
    /**
     * 样衣签收入库
     */
    SAMPLE_GARMENT_RECEIPT,
    /**
     * 样衣领用出库
     */
    SAMPLE_GARMENT_USAGE,
    /**
     * 样衣交付出库
     */
    SAMPLE_GARMENT_DELIVERY,

    // ========== 生产 ==========
    /**
     * 工厂核料出库
     */
    PRODUCTION_MATERIAL_RETURN,

}
