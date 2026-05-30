package com.motiveschina.erp.application.service.shipment;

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

    // 关联出货单ID / Shipment Order ID
    private Long shipmentOrderId;

    // 签署日期 / Date
    private LocalDate contractDate;

    // 卖方 / SELLERS
    private String seller;

    // 买方 / BUYER
    private String buyer;

    // 销售确认号 / Sales Confirmation Number
    private String salesConfirmationNo;

    // 交货日期 / Delivery Date
    private LocalDate deliveryDate;

    // 装货港 / Loading Port
    private String loadingPort;

    // 目的地 / Destination
    private String destination;

    // 付款条款 / Payment Terms
    private String paymentTerms;

    // 总金额(USD) / TOTAL (USD)
    private BigDecimal totalAmount;

    // 备注 / Remark
    private String remark;

    // 合同明细列表 / Contract Items
    private List<ExportContractItem> items = new ArrayList<>();

}
