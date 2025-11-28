package com.motiveschina.erp.domain.shared.no;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Optional;

@Getter
@AllArgsConstructor
public enum OrderType implements DomainEnum {
    UNK("UNK", "未知"),
    SALES_ORDER("SO", "销售订单"),
    QUOTATION("BJD", "报价单");

    private final String code;
    private final String label;

    public static Optional<OrderType> ofCode(String code) {
        for (OrderType orderType : values()) {
            if (orderType.code.equals(code)) {
                return Optional.of(orderType);
            }
        }
        return Optional.of(UNK);
    }
}
