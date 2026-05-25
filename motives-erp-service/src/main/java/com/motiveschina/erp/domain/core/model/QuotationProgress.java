package com.motiveschina.erp.domain.core.model;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum QuotationProgress implements DomainEnum {
    // 待报价
    PENDING("待报价"),
    // 已报价
    COMPLETED("已报价");

    private final String label;
}