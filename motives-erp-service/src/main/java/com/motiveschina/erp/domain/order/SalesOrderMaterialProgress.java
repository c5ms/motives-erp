package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 采购类型枚举
 */
@Getter
@AllArgsConstructor
public enum SalesOrderMaterialProgress implements DomainEnum {
    UNPLACED_PURCHASE("UNPLACED_PURCHASE", "未采购"),
    PURCHASE_IN_PROGRESS("PURCHASE_IN_PROGRESS", "采购中"),
    PARTIAL_PURCHASE("PARTIAL_PURCHASE", "部分采购"),
    PURCHASE_CONFIRMED("PURCHASE_CONFIRMED", "已采购"),
    NO_NEED_TO_PURCHASE ("NO_NEED_TO_PURCHASE", "无需采购");

    private final String code;
    private final String label;
}
