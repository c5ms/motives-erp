package com.motiveschina.erp.application.model.doc;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Getter
@Setter
@FieldNameConstants
public class ExportInvoiceItem {

    // 主键ID
    private Long id;

    // 关联发票ID / Export Invoice ID
    private Long exportInvoiceId;

    // 项号 / No
    private Integer itemNo;

    // 英文品名 / Description of Goods
    private String descriptionEn;

    // 幅宽 / WIDTH
    private String width;

    // 成分 / CONTENT
    private String composition;

    // HS编码 / HS CODE
    private String hsCode;

    // 原产国 / Country of Origin
    private String originCountry;

    // 采购方式 / Purchase Mode
    private String purchaseMode;

    // 数量 / QTY
    private BigDecimal quantity;

    // 英文单位 / Unit of Measurement
    private String unitEn;

    // 单价 / Unit Price
    private BigDecimal unitPrice;

    // 总价 / Total Price Amount
    private BigDecimal totalPrice;

    // 中文品名 / 报关品名
    private String goodsNameCn;

    // 中文单位 / 单位
    private String unitCn;

    // 境内货源地 / Domestic Source
    private String domesticSource;

    // 关联物料出运ID / Material Shipment ID
    private Long materialShipmentId;

    // 关联成衣出运ID / Bulk Shipment ID
    private Long bulkShipmentId;

    // PO号 / PO Number
    private String po;

    // PO子单号 / PO Item
    private String poItem;
}
