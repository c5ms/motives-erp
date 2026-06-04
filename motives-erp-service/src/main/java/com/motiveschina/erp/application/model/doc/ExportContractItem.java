package com.motiveschina.erp.application.model.doc;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Getter
@Setter
@FieldNameConstants
public class ExportContractItem {

    // 主键ID
    private Long id;

    // 关联合同ID / Export Contract ID
    private Long exportContractId;

    // 项号 / NO.
    private Integer itemNo;

    // 货号(英文品名) / ITEM
    private String itemDescription;

    // 数量 / QUANTITY
    private BigDecimal quantity;

    // 单位 / UNIT
    private String unit;

    // 单价(USD) / UNIT PRICE (USD)
    private BigDecimal unitPrice;

    // 总价(USD) / TOTAL (USD)
    private BigDecimal totalPrice;

    // 关联物料出运ID / Material Shipment ID
    private Long materialShipmentId;

    // 关联成衣出运ID / Bulk Shipment ID
    private Long bulkShipmentId;

    // PO号 / PO Number
    private String po;

    // PO子单号 / PO Item
    private String poItem;
}
