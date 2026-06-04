package com.motiveschina.erp.domain.core.constants;

import lombok.experimental.UtilityClass;

@UtilityClass
public class DomainConstants {

    // 金额精度
    public static final int DECIMAL_PRECISION = 18;
    // 金额小数位（数据库存储）
    public static final int DECIMAL_SCALE = 8;
    // 金额计算精度（四舍五入后参与计算）
    public static final int CALCULATION_SCALE = 2;
    // 开票单价小数位（中国增值税发票要求，截断不舍入）
    public static final int INVOICE_UNIT_PRICE_SCALE = 13;
    // 汇率显示精度
    public static final int EXCHANGE_RATE_SCALE = 4;
    // 重量/体积显示精度
    public static final int WEIGHT_VOLUME_SCALE = 4;

    // 大货订单
    public static final String BIZ_BULK_ORDER = "BLK";
    // 报价单
    public static final String BIZ_BULK_QUOTATION = "BJD2";
    // BOM
    public static final String BIZ_BULK_BOM = "BOM";
    // 预算
    public static final String BIZ_BULK_BUDGET = "YS";
    // 出货单
    public static final String BIZ_BULK_SHIPMENT = "ZH";
    // 大货工艺
    public static final String BIZ_BULK_TECHNIC = "GY";
    // 打样单
    public static final String BIZ_SAMPLE_ORDER = "DY";
    // 样衣签收单
    public static final String BIZ_SAMPLE_RECEIPT = "SR";
    // 出口单
    public static final String BIZ_SHIPMENT_ORDER = "CYWT";
    // 出运订舱单
    public static final String BIZ_SHIPMENT_BOOKING = "CYDC";
    // 物流受理单
    public static final String BIZ_LOGISTICS_ACCEPTANCE = "DC";
    // 关务受理
    public static final String BIZ_CUSTOMS_ACCEPTANCE = "BGCLD";
    // 采购申请单
    public static final String BIZ_MATERIAL_PURCHASE_REQUEST = "CGDD";
    // 采购合同
    public static final String BIZ_MATERIAL_PURCHASE_CONTRACT = "CGHT";
    // 物料开发单
    public static final String BIZ_MATERIAL_DEV_ORDER = "WLKF";
    // 样料申请单
    public static final String BIZ_SAMPLE_MATERIAL_REQUEST = "DFY";
    // 物料登记
    public static final String BIZ_MATERIAL_REGISTER_ORDER = "WLDJ";
    // 加工合同
    public static final String BIZ_PRODUCTION_CONTRACT = "MQI";
    // 生产退料单
    public static final String BIZ_FACTORY_MATERIAL_RETURN = "SCHL";
    // 采购收货单
    public static final String BIZ_MATERIAL_PURCHASE_RECEIPT = "CGSL";
    // 采购结算
    public static final String BIZ_MATERIAL_PURCHASE_SETTLEMENT = "CGJS";
    // 物料出运送仓编号
    public static final String BIZ_MATERIAL_SHIPMENT = "WLSC";
    // 库存调拨单
    public static final String BIZ_STOCK_TRANSFER_ORDER = "KCTBD";
    // 盘点单
    public static final String INVENTORY_COLLATE_ORDER = "PDD";
    // 样衣领用单
    public static final String BIZ_SAMPLE_USAGE = "YGL";
    // 样衣入库单
    public static final String BIZ_SAMPLE_GARMENT_INBOUND = "YRK";
    // 样衣出库单
    public static final String BIZ_SAMPLE_GARMENT_OUTBOUND = "YCK";
    // 样衣借样单
    public static final String BIZ_SAMPLE_GARMENT_BORROW = "YJY";
    // 共享账单
    public static final String BIZ_LOGISTICS_BILL_ORDER = "LBO";
    // 其他费用单
    public static final String BIZ_OTHER_FEE_ORDER = "OFO";
    // 发票匹配登记
    public static final String BIZ_INVOICE_MATCH_REQUEST = "FPM";
    // 调厂申请
    public static final String BIZ_PRODUCTION_TRANSFER = "TC";
    // 加工费结算
    public static final String BIZ_PRODUCTION_SETTLEMENT = "JGSK";
    // 物流结算
    public static final String BIZ_LOGISTICS_SETTLEMENT = "CWJS";
    // 关税结算
    public static final String BIZ_TARIFF_SETTLEMENT = "TS";
    // 走货成本单
    public static final String BIZ_SHIPMENT_COST = "ZKCB";
    // 走货发票
    public static final String BIZ_SHIPMENT_INVOICE = "INV";
    // 付款申请
    public static final String BIZ_PAYMENT_REQUEST = "FKSQ";
    // VAS BOM
    public static final String BIZ_VAS_BOM = "VAS";
    // 物料发票对开登记单
    public static final String BIZ_MATERIAL_INVOICE_COUNTERPART_REGISTER = "WLFK";
    // 成衣发票对开记录
    public static final String BIZ_GARMENT_INVOICE_COUNTERPART = "CYDK";
    // 物料我司品号
    public static final String BIZ_MATERIAL_INTERNAL_ARTICLE = "JTL";
    // 物料价格
    public static final String BIZ_MATERIAL_PRICE = "WLJG";
    // 运输委托单
    public static final String BIZ_TRANSPORT_ORDER = "CY";
    // 出口险单据
    public static final String BIZ_SINOSURE = "SIN";

}
