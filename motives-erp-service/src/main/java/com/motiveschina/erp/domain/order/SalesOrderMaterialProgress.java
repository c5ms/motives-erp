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
    /** 未采购 */
    UNPLACED_PURCHASE(false, false),
    /** 采购中 */
    PURCHASE_IN_PROGRESS(true, false),
    /** 已采购 */
    PURCHASE_CONFIRMED(true, true),
    /** 无需采购 */
    NO_NEED_TO_PURCHASE(false, true);

    /** 是否采购中 */
    private final boolean isPurchased;
    /** 是否完成 */
    private final boolean isCompleted;
}
