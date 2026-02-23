package com.motiveschina.erp.domain.inventory;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum InventorySource implements DomainEnum {
    /**
     * 结转
     */
    FORWARD,
    /**
     * 采购
     */
    PURCHASE,
    /**
     * 调拨
     */
    TRANSFER,

    /**
     * 样衣签收
     */
    SAMPLE_RECEIPT,

    /**
     * 打样单签收
     */
    SAMPLE_ORDER
}
