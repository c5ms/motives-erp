package com.motiveschina.erp.domain.inventory.transfer;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum StockTransferOrderStatus implements DomainEnum {
    /**
     * 草稿
     */
    DRAFT,
    /**
     * 生效
     */
    EFFECTIVE,
    /**
     * 已撤销
     */
    REVOKED
}
