package com.motiveschina.erp.application.model.doc;

import com.motiveschina.erp.domain.sys.partner.Customer;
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
public class ExportInvoice {

    // 主键ID
    private Long id;

    // 发票号 / Invoice No
    private String invoiceNo;

    // 关联出运单ID / Bulk Shipment Order ID
    private Long bulkShipmentOrderId;

    // 发票日期 / Invoice Date
    private LocalDate invoiceDate;

    // 卖方名称 / Seller Name
    private String sellerName;

    // 卖方地址 / Seller Address
    private String sellerAddress;

    // 买方名称 / Importer Name
    private String importerName;

    // 买方TIN / Importer's TIN
    private String importerTin;

    // 买方地址 / Importer's Full Address
    private String importerAddress;

    // 贸易条款(INCOTERMS) / Terms of Sale (INCOTERMS)
    private String incoterms;

    // 付款方式 / Terms of Payment
    private String paymentTerms;

    // 币制 / Invoice Currency
    private String currency;

    // 银行许可证日期和编号 / Bank Permit Date and No
    private String bankPermitDateNo;

    // 买卖双方关系 / Trader (Buyer and Seller) Relationship
    private Boolean traderRelation;

    // 形式发票号 / Proforma Invoice No and Date
    private String proformaInvoiceNo;

    // 买方 / Buyer
    private String buyer;

    // 发货地 / Place of Consignment
    private String consignmentPlace;

    // 最终目的地 / Final Destination
    private String finalDestination;

    // 运输方式 / Mode of Shipment
    private String shipmentMode;

    // 运费 / Freight
    private BigDecimal freight;

    // 保险费 / Insurance
    private BigDecimal insurance;

    // 装卸费 / Handling, Loading, Unloading Costs
    private BigDecimal handlingCost;

    // 其他费用 / Other Payments Or Charges
    private BigDecimal otherCharges;

    // 折扣金额 / Discounts Amount
    private BigDecimal discountAmount;

    // 总金额 / Total Invoice Value Amount
    private BigDecimal totalAmount;

    // 银行名称 / Export's Banker Name
    private String bankerName;

    // 银行地址 / Export's Banker Address
    private String bankerAddress;

    // 备注 / Remark
    private String remark;

    // 收货方
    private Customer consigneeCustomer;

    // 出货日期
    private LocalDate shipDate;

    // 发票明细列表 / Invoice Items
    private List<ExportInvoiceItem> items = new ArrayList<>();

}
