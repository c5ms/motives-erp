package com.motiveschina.erp.domain.inventory;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum InventoryType implements DomainEnum {

   // ----------物料 --------
    //大货物料
    BULK_MATERIAL,

    //生产余料
    PRODUCTION_LEFTOVER;

    //todo
    // 大货备料 ： 一定是物料
    // 保留的样品
    // 退货的成衣
}
