package com.motiveschina.erp.domain.shared.model;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SettlementStatus implements DomainEnum {
    PENDING("待结算"),
    ONGOING("结算中"),
    COMPLETED("已结算");

    private final String label;
}
