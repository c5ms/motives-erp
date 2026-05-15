package com.motiveschina.erp.domain.core.constants;

import lombok.experimental.UtilityClass;

@UtilityClass
public class DomainConstants {

    // 金额精度
    public static final int DECIMAL_PRECISION = 18;
    // 金额小数位
    public static final int DECIMAL_SCALE = 8;

    // 开票单价小数位（中国增值税发票要求）
    public static final int INVOICE_UNIT_PRICE_SCALE = 13;

    // 大货订单
    public static final String BIZ_BULK_ORDER = "BLK";
    // 报价单
    public static final String BIZ_BULK_QUOTATION = "BJD2";
    // BOM
    public static final String BIZ_BULK_BOM = "BOM";
    // 预算
    public static final String BIZ_BULK_BUDGET = "YS";
    // 走后计划
    public static final String BIZ_BULK_SHIPMENT = "ZH";
    // 大货工艺
    public static final String BIZ_BULK_TECHNIC = "GY";
    // 打样单
    public static final String BIZ_SAMPLE_ORDER = "DY";
    // 样衣签收单
    public static final String BIZ_SAMPLE_RECEIPT = "SR";
    // 出运委托
    public static final String BIZ_DELIVERY_REQUEST = "CYWT";
    // 订舱
    public static final String BIZ_DELIVERY_BOOKING = "DC";
    // 报关受理
    public static final String BIZ_CUSTOMS_DECLARATION = "BGCLD";
    // 采购单
    public static final String BIZ_MATERIAL_PURCHASE_CONTRACT = "CGHT";
    // 采购单
    public static final String BIZ_MATERIAL_PURCHASE_ORDER = "CGDD";
    // 物料开发单
    public static final String BIZ_MATERIAL_DEV_ORDER = "WLKF";
    // 掉放样申请
    public static final String BIZ_MATERIAL_SAMPLE_ORDER = "DFY";
    // 物料登记
    public static final String BIZ_MATERIAL_REGISTER_ORDER = "WLDJ";
    // 加工合同
    public static final String BIZ_PRODUCTION_CONTRACT = "MQI";
    // 生产退料
    public static final String BIZ_FACTORY_MATERIAL_RETURN = "SCHL";
    // 采购收货
    public static final String BIZ_MATERIAL_PURCHASE_RECEIPT = "CGSL";
    // 采购结算
    public static final String BIZ_MATERIAL_PURCHASE_SETTLEMENT = "CGJS";
    // 物料出运送仓编号
    public static final String BIZ_MATERIAL_SHIPMENT = "WLSC";
    // 结算单
    public static final String BIZ_SETTLEMENT_ORDER = "JSD";
    // 库存v2调拨单
    public static final String BIZ_STOCK_TRANSFER_ORDER = "KCTBD";
    // 盘点单
    public static final String INVENTORY_COLLATE_ORDER = "PDD";
    // 样衣登记
    public static final String BIZ_SAMPLE_GARMENT_REGISTER = "YGR";
    // 样衣领用单
    public static final String BIZ_SAMPLE_GARMENT_RECEIPT = "YGL";
    // 样衣交付单
    public static final String BIZ_SAMPLE_DELIVERY = "SD";
    // 样衣入库单
    public static final String BIZ_SAMPLE_GARMENT_INBOUND = "YRK";
    // 样衣出库单
    public static final String BIZ_SAMPLE_GARMENT_OUTBOUND = "YCK";
    // 样衣借样单
    public static final String BIZ_SAMPLE_GARMENT_BORROW = "YJY";
    // 共享账单
    public static final String BIZ_LOGISTICS_BILL_ORDER = "LBO";
    // 共享账单
    public static final String BIZ_OTHER_FEE_ORDER = "OFO";
    // 发票匹配登记
    public static final String BIZ_INVOICE_MATCH_REQUEST = "FPM";
    // 调厂申请
    public static final String BIZ_PRODUCTION_TRANSFER = "TC";
    // 加工费结算
    public static final String BIZ_PRODUCTION_SETTLEMENT = "JGSK";
    // 船务费结算
    public static final String BIZ_DELIVERY_BOOKING_SETTLEMENT = "CWJS";
    // 走货成本单
    public static final String BIZ_SHIPMENT_COST = "ZKCB";
    // 付款申请
    public static final String BIZ_PAYMENT_REQUEST = "FKSQ";
    // VAS BOM
    public static final String BIZ_VAS_BOM = "VAS";
    // 物料测试申请
    public static final String BIZ_MATERIAL_TEST_REQUEST = "WLCS";
    // 物料发票对开登记单
    public static final String BIZ_MATERIAL_INVOICE_COUNTERPART_REGISTER = "WLFK";
    // 成衣发票对开记录
    public static final String BIZ_GARMENT_INVOICE_COUNTERPART = "CYDK";
    // 物料我司品号
    public static final String BIZ_MATERIAL_INTERNAL_ARTICLE = "JTL";

}
