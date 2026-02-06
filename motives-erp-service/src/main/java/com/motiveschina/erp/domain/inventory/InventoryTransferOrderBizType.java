package com.motiveschina.erp.domain.inventory;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum InventoryTransferOrderBizType implements DomainEnum {

    /**
     * 采购调拨
     */
    PURCHASE_ALLOCATE,

    /**
     * 物料调厂
     */
    FACTORY_CHANGE,

    /**
     * 成衣调拨
     */
    GARMENT_ALLOCATE;
}
