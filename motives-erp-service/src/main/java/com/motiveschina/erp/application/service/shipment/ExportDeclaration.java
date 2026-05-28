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
public class ExportDeclaration {

    // 主键ID
    private Long id;

    // 报关单编号 / Customs No
    private String no;

    // 关联出货单ID / Shipment Order ID
    private Long shipmentOrderId;

    // 预录入编号 / Pre-entry No
    private String preEntryNo;

    // 海关编号 / Customs No
    private String customsNo;

    // 境内发货人名称 / Domestic Sender Name
    private String domesticSender;

    // 境内发货人海关注册号 / Domestic Sender Customs Registration No
    private String domesticSenderCode;

    // 境外收货人名称 / Overseas Receiver Name
    private String overseasReceiver;

    // 境外收货人编码 / Overseas Receiver Code
    private String overseasReceiverCode;

    // 生产销售单位名称 / Production Unit Name
    private String productionUnit;

    // 生产销售单位编码 / Production Unit Code
    private String productionUnitCode;

    // 出境关别 / Exit Customs
    private String exitCustoms;

    // 出口日期 / Export Date
    private LocalDate exportDate;

    // 申报日期 / Declare Date
    private LocalDate declareDate;

    // 备案号 / Record No
    private String recordNo;

    // 运输方式 / Transport Mode
    private String transportMode;

    // 运输工具名称及航次号 / Transport Tool Name and Voyage No
    private String transportTool;

    // 提运单号 / Bill No
    private String billNo;

    // 监管方式 / Supervise Mode
    private String superviseMode;

    // 征免性质 / Exemption Nature
    private String exemptionNature;

    // 许可证号 / License No
    private String licenseNo;

    // 合同协议号 / Contract No
    private String contractNo;

    // 贸易国(地区) / Trade Country
    private String tradeCountry;

    // 运抵国(地区) / Arrival Country
    private String arrivalCountry;

    // 指运港 / Destination Port
    private String destinationPort;

    // 离境口岸 / Exit Port
    private String exitPort;

    // 包装种类 / Package Type
    private String packageType;

    // 件数 / Package Count
    private Integer packageCount;

    // 毛重(千克) / Gross Weight (KGS)
    private BigDecimal grossWeight;

    // 净重(千克) / Net Weight (KGS)
    private BigDecimal netWeight;

    // 成交方式 / Deal Mode
    private String dealMode;

    // 运费 / Freight
    private BigDecimal freight;

    // 保费 / Insurance
    private BigDecimal insurance;

    // 杂费 / Other Fee
    private BigDecimal otherFee;

    // 随附单证及编号 / Attached Documents
    private String attachedDocs;

    // 标记唛码及备注 / Marks and Remarks
    private String marksRemarks;

    // 特殊关系确认 / Special Relation Confirm
    private Boolean specialRelationConfirm;

    // 价格影响确认 / Price Influence Confirm
    private Boolean priceInfluenceConfirm;

    // 支付特许权使用费确认 / Royalty Payment Confirm
    private Boolean royaltyPaymentConfirm;

    // 报关人员 / Customs Staff
    private String customsStaff;

    // 报关人员证号 / Customs Staff ID
    private String customsStaffId;

    // 电话 / Phone
    private String customsStaffPhone;

    // 申报单位 / Declare Unit
    private String declareUnit;

    // 生成状态 / Document Status
    private DocumentStatus status = DocumentStatus.DRAFT;

    // 备注 / Remark
    private String remark;

    // 报关单明细列表 / Declaration Items
    private List<ExportDeclarationItem> items = new ArrayList<>();

    public void confirm() {
        this.status = DocumentStatus.CONFIRMED;
    }

    public boolean canEdit() {
        return this.status.canEdit();
    }

    public boolean canDelete() {
        return this.status.canDelete();
    }
}
