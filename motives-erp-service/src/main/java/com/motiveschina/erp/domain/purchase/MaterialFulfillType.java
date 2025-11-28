package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum MaterialFulfillType implements DomainEnum {
    PURCHASE("PURCHASE", "采购"),
    TRANSFER("TRANSFER", "调拨"),
    ;

    private final String code;
    private final String label;
}
