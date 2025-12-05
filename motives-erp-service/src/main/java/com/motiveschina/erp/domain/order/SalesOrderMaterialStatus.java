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

    private final boolean canBeCompleted;
}
