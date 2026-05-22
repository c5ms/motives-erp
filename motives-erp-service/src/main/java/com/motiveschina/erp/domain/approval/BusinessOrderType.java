package com.motiveschina.erp.domain.approval;

import com.motiveschina.erp.application.common.DingProperties;
import com.motiveschina.erp.framework.core.DomainEnum;

public enum BusinessOrderType implements DomainEnum {
    PURCHASE_ORDER,
    PRODUCTION_CONTRACT,
    QUOTATION;

    public static BusinessOrderType fromProcessCode(String processCode, DingProperties properties) {
        if (properties == null || properties.getCode() == null) {
            return null;
        }
        if (processCode.equals(properties.getCode().getPurchase())) {
            return PURCHASE_ORDER;
        }
        if (processCode.equals(properties.getCode().getProduction())) {
            return PRODUCTION_CONTRACT;
        }
        if (processCode.equals(properties.getCode().getQuotation())) {
            return QUOTATION;
        }
        return null;
    }
}