package com.motiveschina.erp.domain.inventory.transfer;

import com.motiveschina.erp.framework.core.DomainEnum;

/**
 * 物料调拨计划状态（由调拨单控制，类似采购计划由采购单控制）
 */
public enum MaterialTransferScheduleStatus implements DomainEnum {
    /**
     * 待入调拨单
     */
    ORDER_PENDING,
    /**
     * 已入调拨单（草稿）
     */
    ORDER_DRAFT,
    /**
     * 调拨单已确认 / 已收料
     */
    ORDER_EFFECTIVE
}
