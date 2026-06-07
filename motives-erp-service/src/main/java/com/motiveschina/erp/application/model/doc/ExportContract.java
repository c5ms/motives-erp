package com.motiveschina.erp.application.model.doc;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@FieldNameConstants
public class ExportContract {

    // 主键ID
    private Long id;

    // 合同号 / CONTRACT NO.
    private String contractNo;

    // 关联出运单ID / Bulk Shipment Order ID
    private Long bulkShipmentOrderId;

    // 签署日期 / Date
    private LocalDate contractDate;

    // 卖方 / SELLERS
    private String seller;

    // 卖方中文 / SELLERS CN
    private String sellerCn;

    // 卖方地址 / SELLERS ADDRESS
    private String sellerAddress;

    // 买方 / BUYER
    private String buyer;

    // 销售确认号 / Sales Confirmation Number
    private String salesConfirmationNo;

    // 出口日期 / Export Date
    private LocalDate exportDate;

    // 交付日期 / Delivery Date
    private LocalDate deliveryDate;

    // 装货港 / Loading Port
    private String loadingPort;

    // 目的地 / Destination
    private String destination;

    // 付款条款 / Payment Terms
    private String paymentTerms;

    // 价格条款 / incoterms
    private String incoterms;

    // 总金额(USD) / TOTAL (USD)
    private BigDecimal totalAmount;

    // 备注 / Remark
    private String remark;

    // 合同明细列表 / Contract Items
    private List<ExportContractItem> items = new ArrayList<>();

}
