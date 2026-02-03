package com.motiveschina.erp.domain.shared.model;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum InvoiceType implements DomainEnum {
    VAT("增值税发票"),
    NORMAL("普通发票"),
    NONE("无发票");

    private final String label;
}
