package com.motiveschina.erp.application.model.doc;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Getter
@Setter
@FieldNameConstants
public class ExportPackingListItem {

    // 主键ID
    private Long id;

    // 关联装箱单ID / Export Packing List ID
    private Long exportPackingListId;

    // 项号 / No
    private Integer itemNo;

    // 英文品名 / Description of Goods
    private String descriptionEn;

    // 幅宽 / WIDTH
    private String width;

    // 成分 / CONTENT
    private String composition;

    // 数量 / QUANTITY
    private BigDecimal quantity;

    // 英文单位 / Unit of Measurement
    private String unitEn;

    // 净重(KGS) / N.W. (KGS)
    private BigDecimal netWeight;

    // 毛重(KGS) / G.W. (KGS)
    private BigDecimal grossWeight;

    // 体积(CBM) / MEASUREMENT (CBM)
    private BigDecimal measurement;

    // 箱数 / TTL:PKGS
    private Integer packageCount;

    // 关联物料出运ID / Material Shipment ID
    private Long materialShipmentId;

    // 关联成衣出运ID / Bulk Shipment ID
    private Long bulkShipmentId;

    // PO号 / PO Number
    private String po;

    // PO子单号 / PO Item
    private String poItem;
}
