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
    /**
     * 草稿
     */
    DRAFT,
    /**
     * 已提交
     */
    SUBMITTED,
    /**
     * 已撤销
     */
    CANCELED,
    /**
     * 已作废
     */
    INVALID;

}
