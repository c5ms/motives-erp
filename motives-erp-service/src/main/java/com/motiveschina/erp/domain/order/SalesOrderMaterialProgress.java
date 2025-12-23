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
    PENDING(false),
    /** 采购中 */
    IN_PROGRESS(true),
    /** 已完成 */
    COMPLETED(true),
    /** 不采购 */
    EXEMPT(false);


    private final boolean hasPurchased;


}
