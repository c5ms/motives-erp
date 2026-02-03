package com.motiveschina.erp.domain.shared.model;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SettlementMethod implements DomainEnum {
    TRANSFER("转账"),
    CASH("现金"),
    FREE("免费");

    private final String label;
}
