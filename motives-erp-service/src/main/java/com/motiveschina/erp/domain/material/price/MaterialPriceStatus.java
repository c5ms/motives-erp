package com.motiveschina.erp.domain.material.price;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MaterialPriceStatus {

    DRAFT("草稿"),
    REVIEWING("审批中"),
    ENABLED("已生效"),
    REJECTED("审批拒绝");

    private final String label;
}