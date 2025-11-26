package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SalesOrderBudgetType implements DomainEnum {

    PROCESSING_FEE("PROCESSING_FEE", "加工费"),
    FABRIC_FEE("FABRIC_FEE", "面料费"),
    SHIPPING_FEE("SHIPPING_FEE", "运输费"),
    MANAGEMENT_FEE("MANAGEMENT_FEE", "管理费");
    private final String code;
    private final String label;
}
