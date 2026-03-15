package com.motiveschina.erp.domain.inventory.transaction;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 库存变动方向：入库/出库
 */
@Getter
@AllArgsConstructor
public enum StockTransactionType implements DomainEnum {
    /**
     * 入库
     */
    IN("IN", "入库"),
    /**
     * 出库
     */
    OUT("OUT", "出库");

    private final String code;
    private final String desc;
}
