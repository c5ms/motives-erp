package com.motiveschina.erp.domain.inventory.stock;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 库存状态
 */
@Getter
@AllArgsConstructor
public enum StockStatus implements DomainEnum {
    /**
     * 正常 - 可正常流转
     */
    NORMAL,
    /**
     * 出清 - 数量已清零
     */
    EMPTY
}
