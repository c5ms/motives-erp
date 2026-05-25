package com.motiveschina.erp.domain.core.model;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SettlementProgress implements DomainEnum {
    // 待结算
    PENDING("待结算"),
    // 结算中
    ONGOING("结算中"),
    // 已结算
    COMPLETED("已结算");

    private final String label;
}
