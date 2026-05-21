package com.motiveschina.erp.domain.core.model;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 公共收款方类型枚举
 * <p>
 * 用于费用单据、物流账单等场景，统一收款方类型定义。
 * 支持：供应商、加工厂、客户、货代、第三方公司。
 */
@Getter
@AllArgsConstructor
public enum PayeeType implements DomainEnum {
    SUPPLIER("供应商"),
    FACTORY("加工厂"),
    CUSTOMER("客户"),
    FORWARDER("货代"),
    THIRD_COMPANY("第三方公司");

    private final String label;
}
