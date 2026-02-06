package com.motiveschina.erp.domain.inventory;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum InventoryTransferOrderStatus implements DomainEnum {
    /**
     * 草稿
     */
    DRAFT,
    /**
     * 审核中
     */
    REVIEW,
    /**
     * 审核拒绝
     */
    REFUSE,
    /**
     * 执行中
     */
    ONGOING,
    /**
     * 已完成
     */
    COMPLETED;
}
