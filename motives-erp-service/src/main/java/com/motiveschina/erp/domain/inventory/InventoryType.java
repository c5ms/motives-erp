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

    //生产备料
    PREPARATION_MATERIAL,

    //生产余料
    PRODUCTION_LEFTOVER,

    // 样衣（签收入库）
    SAMPLE_GARMENT
}
