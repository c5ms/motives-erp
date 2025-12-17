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
    PENDING,
    /** 采购中 */
    IN_PROGRESS,
    /** 已完成 */
    COMPLETED,
    /** 不采购 */
    EXEMPT;

}
