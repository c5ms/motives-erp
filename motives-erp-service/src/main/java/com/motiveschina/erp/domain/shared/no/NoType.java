package com.motiveschina.erp.domain.shared.no;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum NoType {
    UNK("UNK", "未知"),
    SALES_ORDER("SO", "销售订单"),
    QUOTATION("BJD", "报价单"),
    SALES_ORDER_PLAN("GD", "跟单计划"),
    PURCHASE_ORDER("CG", "采购单"),
    MATERIAL_DELIVERY_NOTES("SHD", "送货通知单");

    private final String code;
    private final String label;

}
