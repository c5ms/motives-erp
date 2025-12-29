package com.motiveschina.erp.domain.inventory;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum InventoryOperation implements DomainEnum {
    IN("IN", "入库"),
    OUT("OUT", "出库"),
    TRANSFER("TRANSFER", "调拨"),
    ADJUSTMENT("ADJUSTMENT", "调整");

    private final String code;
    private final String desc;

}
