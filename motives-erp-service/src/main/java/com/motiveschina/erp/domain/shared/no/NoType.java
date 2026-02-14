package com.motiveschina.erp.domain.shared.no;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum NoType {
    UNK("UNK", "未知"),

    // 大货
    BULK_ORDER("SO", "大货订单"),
    BULK_QUOTATION("BJD", "大货报价单"),
    BULK_BOM("BOM", "物料清单"),
    BULK_BUDGET("YS", "大货预算"),
    BULK_SHIPMENT("ZHJH", "大货计划"),
    DELIVERY_REQUEST("CYWT", "出运委托"),
    DELIVERY_ORDER("HYD", "货运单"),
    DELIVERY_BOOKING("DC", "订舱"),
    CUSTOMS_EXPORT_REQUEST("BGWT", "报关委托"),


    MATERIAL_PURCHASE_CONTRACT("CGHT", "采购合同"),
    MATERIAL_PREPARATION("BL", "备料单"),
    MATERIAL_DEV_ORDER("MKF", "物料开发单"),
    MATERIAL_SAMPLE_ORDER("DFY", "物料掉放样"),
    MATERIAL_REGISTER_ORDER("WLDJ", "物料登记单"),
    MATERIAL_CHANGE_ORDER("WLBG", "物料变更单"),
    PRODUCTION_CONTRACT("MQI", "加工合同"),
    FACTORY_MATERIAL_RECEIPT("GCSL", "工厂收料单"),
    FACTORY_MATERIAL_RETURN("GCHL", "工厂核料单"),
    PRODUCTION_MATERIAL_RECEIPT("SL", "收料单"),
    MATERIAL_PURCHASE_RETURN("TL", "退料单"),
    SETTLEMENT_ORDER("JS", "结算单"),
    TECHNIC_MANUAL("GYSC", "大货工艺书"),
    TRANSFER_ORDER("TO", "调拨单");

    private final String code;
    private final String label;

}
