package com.motiveschina.erp.application.model.doc;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Getter
@Setter
@FieldNameConstants
public class ExportDeclarationItem {

    // 主键ID
    private Long id;

    // 关联报关单ID / Export Declaration ID
    private Long exportDeclarationId;

    // 商品项号 / Item No
    private Integer itemNo;

    // 商品HS编码 / HS Code
    private String hsCode;

    // 商品名称(中文) / Goods Name (Chinese)
    private String goodsName;

    // 商品名称(英文) / Goods Name (English)
    private String goodsNameEn;

    // 规格型号 / Goods Specification
    private String goodsSpec;

    // 申报数量 / Declare Quantity
    private BigDecimal declareQty;

    // 申报单位 / Declare Unit
    private String declareUnit;

    // 申报单价 / Declare Price
    private BigDecimal declarePrice;

    // 申报总价 / Declare Total Price
    private BigDecimal declareTotalPrice;

    // 币制 / Currency
    private String currency;

    // 原产国(地区) / Origin Country
    private String originCountry;

    // 最终目的国(地区) / Final Country
    private String finalCountry;

    // 境内货源地 / Domestic Source
    private String domesticSource;

    // 征免方式 / Exemption Mode
    private String exemptionMode;

    // 中文成分 / Composition (Chinese)
    private String composition;

    // 关联物料出运ID / Material Shipment ID
    private Long materialShipmentId;

    // 关联成衣出运ID / Bulk Shipment ID
    private Long bulkShipmentId;

    // PO号 / PO Number
    private String po;

    // PO子单号 / PO Item
    private String poItem;
}
