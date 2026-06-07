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
public class ExportPackingList {

    // 主键ID
    private Long id;

    // 装箱单号 / Packing List No
    private String packingListNo;

    // 关联出运单ID / Bulk Shipment Order ID
    private Long bulkShipmentOrderId;

    // 发票号 / Invoice No and Date
    private String invoiceNo;

    // 发票日期 / Invoice Date
    private LocalDate invoiceDate;

    // 发票币制 / Invoice Currency
    private String invoiceCurrency;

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

    // 银行许可证日期和编号 / Bank Permit Date and No
    private String bankPermitDateNo;

    // 买卖双方关系 / Trader (Buyer and Seller) Relationship
    private Boolean traderRelation;

    // 形式发票号 / Proforma Invoice No and Date
    private String proformaInvoiceNo;

    // 买方 / Buyer
    private String buyer;

    // 项目名称 / Project Name
    private String projectName;

    // 收货人 / Consignee
    private String consignee;

    // 发货地址 / Shipping Address
    private String shippingAddress;

    // 发货地 / Place of Consignment
    private String consignmentPlace;

    // 最终目的地 / Final Destination
    private String finalDestination;

    // 运输方式 / Mode of Shipment
    private String shipmentMode;

    // 总净重(KGS) / Net Weight (KGS)
    private BigDecimal totalNetWeight;

    // 总毛重(KGS) / Gross Weight (KGS)
    private BigDecimal totalGrossWeight;

    // 总件数(PKGS) / Total Package (PKGS)
    private Integer totalPackages;

    // 总体积(CBM) / Total Measurement
    private BigDecimal totalMeasurement;

    // 尺寸(mm) / Dimension (L*W*H mm)
    private String dimension;

    // 备注 / Remark
    private String remark;

    // 出货日期
    private LocalDate shipDate;

    // 收货方
    private Customer consigneeCustomer;

    // 装箱单明细列表 / Packing List Items
    private List<ExportPackingListItem> items = new ArrayList<>();

}
