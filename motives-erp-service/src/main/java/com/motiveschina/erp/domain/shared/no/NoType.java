package com.motiveschina.erp.domain.shared.no;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum NoType {
    UNK("UNK", "未知"),
    SALES_ORDER("SO", "大货订单"),
    QUOTATION("BJD", "报价单"),
    SALES_ORDER_PLAN("GD", "跟单计划"),
    BULK_BUDGET("YS", "大货预算"),
    PURCHASE_ORDER("CG", "采购单"),
    PURCHASE_DELIVERY("PDL", "送货通知单"),
    PURCHASE_CONTRACT("CGHT", "采购合同"),
    MATERIAL_PREPARATION("BL", "备料单"),
    PRODUCTION_CONTRACT("MQI", "加工合同"),
    FACTORY_MATERIAL_RECEIPT("GCSL", "工厂收料单"),
    FACTORY_MATERIAL_RETURN("GCHL", "工厂核料单"),
    MATERIAL_RECEIPT("SL", "收料单"),
    SETTLEMENT_ORDER("JS", "结算单"),
    TECHNIC_MANUAL("GYSC", "工艺书");

    private final String code;
    private final String label;

}
