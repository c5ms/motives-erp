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
    /** 待采购 */
    PENDING(false, false),
    /** 采购中 */
    IN_PROGRESS(true, false),
    /** 已完成 */
    COMPLETED(true, true),
    /** 不采购 */
    EXEMPT(false, true);

    /** 是否采购中 */
    private final boolean isPurchased;
    /** 是否完成 */
    private final boolean isCompleted;
}
