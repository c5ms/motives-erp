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
    UNPLACED_PURCHASE("UNPLACED_PURCHASE", "未采购",false,false),
    PURCHASE_IN_PROGRESS("PURCHASE_IN_PROGRESS", "采购中",true,false),
    PURCHASE_CONFIRMED("PURCHASE_CONFIRMED", "已采购",true,true),
    NO_NEED_TO_PURCHASE("NO_NEED_TO_PURCHASE", "无需采购",false,true);

    private final String code;
    private final String label;
    private final boolean isPurchased;
    private final boolean isCompleted;
}
