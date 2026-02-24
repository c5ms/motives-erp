package com.motiveschina.erp.domain.inventory;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum InventoryLogOperation implements DomainEnum {
    // 工厂核料
    FACTORY_MATERIAL_REMAIN,
    // 工厂核料撤销
    FACTORY_MATERIAL_REMAIN_CANCEL,
    // 工厂结转转出
    OUT_FACTORY_MATERIAL_FORWARD,
    // 工厂结转转入
    IN_FACTORY_MATERIAL_FORWARD,
    // 采购收料
    MATERIAL_PURCHASE_RECEIPT,
    // 采购收料撤回
    MATERIAL_PURCHASE_RECEIPT_CANCEL,
    // 采购退料
    MATERIAL_PURCHASE_RETURN,
    // 采购退料撤回
    MATERIAL_PURCHASE_RETURN_CANCEL,
    // 采购调拨转出
    OUT_PURCHASE_TRANSFER,
    // 采购调拨转出撤回
    OUT_PURCHASE_TRANSFER_CANCEL,
    // 采购调拨转入
    IN_PURCHASE_TRANSFER,
    // 库存盘点
    COLLATE,
    // 调整
    ADJUSTMENT,

    // 样衣签收入库
    SAMPLE_GARMENT_RECEIPT,
    // 样衣签收入库撤销
    SAMPLE_GARMENT_RECEIPT_CANCEL,
    // 样衣领用出库
    SAMPLE_GARMENT_USAGE,
    // 样衣领用出库撤销
    SAMPLE_GARMENT_USAGE_CANCEL,
    // 样衣交付出库
    SAMPLE_GARMENT_DELIVERY,
    // 样衣交付出库撤销
    SAMPLE_GARMENT_DELIVERY_CANCEL
}
