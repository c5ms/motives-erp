package com.motiveschina.erp.domain.shared.model;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 费用支付方类型枚举
 * <p>
 * 用于费用单据、物流账单等场景，定义费用由谁支付。
 * 与 PayeeType（收款方类型）对称。
 */
@Getter
@AllArgsConstructor
public enum PayerType implements DomainEnum {
    COMPANY("公司支付"),
    CUSTOMER("客户支付"),
    OTHER("其他方支付");

    private final String label;
}
