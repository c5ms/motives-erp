package com.motiveschina.erp.domain.inventory;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum InventoryLogOperation implements DomainEnum {
    FACTORY_MATERIAL_REMAIN("FACTORY_MATERIAL_REMAIN", "工厂核料"),
    FACTORY_MATERIAL_REMAIN_CANCEL("FACTORY_MATERIAL_REMAIN_CANCEL", "工厂核料撤销"),
    OUT_FACTORY_MATERIAL_FORWARD("OUT_FACTORY_MATERIAL_FORWARD", "工厂结转转出"),
    IN_FACTORY_MATERIAL_FORWARD("IN_FACTORY_MATERIAL_FORWARD", "工厂结转转入"),

    // 采购相关
    MATERIAL_PURCHASE_RECEIPT("MATERIAL_PURCHASE_RECEIPT", "采购收料"),
    MATERIAL_PURCHASE_RECEIPT_CANCEL("MATERIAL_PURCHASE_RECEIPT", "采购收料撤回"),
    MATERIAL_PURCHASE_RETURN("MATERIAL_PURCHASE_RETURN", "采购退料"),
    MATERIAL_PURCHASE_RETURN_CANCEL("MATERIAL_PURCHASE_RETURN_CANCEL", "采购退料撤回"),

    OUT_PURCHASE_TRANSFER("OUT_PURCHASE_TRANSFER", "采购调拨转出"),
    OUT_PURCHASE_TRANSFER_CANCEL("OUT_PURCHASE_TRANSFER_CANCEL", "采购调拨转出撤回"),
    IN_PURCHASE_TRANSFER("IN_PURCHASE_TRANSFER", "采购调拨转入"),

    ADJUSTMENT("ADJUSTMENT", "调整");

    private final String code;
    private final String desc;

}
