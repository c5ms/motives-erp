package com.motiveschina.erp.domain.core.model;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum InvoiceProgress implements DomainEnum {
    // 未开票
    NONE("未开票"),
    // 部分开票
    PARTIAL("部分开票"),
    // 全部开票
    FULL("全部开票");

    private final String label;
}