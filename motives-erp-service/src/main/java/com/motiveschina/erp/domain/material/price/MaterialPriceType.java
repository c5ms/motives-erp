package com.motiveschina.erp.domain.material.price;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MaterialPriceType {

    STANDARD("标准价"),
    SPECIAL("特价"),
    EXCLUSIVE("独占价");

    private final String label;
}