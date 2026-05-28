package com.motiveschina.erp.domain.purchase;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum SettlementMethod {

    CASH("现金"),
    TRANSFER("转账"),
    NO_FEE("无费用");

    private final String label;
}