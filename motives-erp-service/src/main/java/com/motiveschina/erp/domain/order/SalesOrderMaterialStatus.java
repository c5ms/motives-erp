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
    DRAFT("DRAFT", "草稿"),
    SUBMITTED ("SUBMITTED", "已提交"),
    CANCELED ("CANCELED", "已取消");

    private final String code;
    private final String label;
}
