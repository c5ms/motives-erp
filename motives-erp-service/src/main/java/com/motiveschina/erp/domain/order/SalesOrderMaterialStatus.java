package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 销售订单物料状态
 */
@Getter
@AllArgsConstructor
public enum SalesOrderMaterialStatus implements DomainEnum {
    /** 草稿 */
    DRAFT(false),
    /** 已提交 */
    SUBMITTED(true),
    /** 已取消 */
    CANCELED(true);

    /**
     * true 表示当前用料可以被完成，如果为false，表示当前用料不可以完成
     */
    private final boolean canBeCompleted;
}
