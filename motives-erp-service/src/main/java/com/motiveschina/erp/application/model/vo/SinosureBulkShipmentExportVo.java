package com.motiveschina.erp.application.model.vo;

import cn.afterturn.easypoi.excel.annotation.Excel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

/**
 * 出口险成衣走货计划导出VO（中信保格式）
 */
@Data
@Schema(description = "出口险成衣走货计划导出VO")
public class SinosureBulkShipmentExportVo {

    @Excel(name = "序号", width = 8)
    private String seqNo;

    @Excel(name = "开证行SWIFT", width = 15)
    private String blank1;

    @Excel(name = "开证行英文名称", width = 25)
    private String blank2;

    @Excel(name = "开证行英文地址", width = 30)
    private String blank3;

    @Excel(name = "中信保买方代码", width = 15)
    private String insuranceBuyerCode;

    @Excel(name = "合同卖方主体", width = 15)
    private String blank4;

    @Excel(name = "卖方主体角色", width = 12)
    private String blank5;

    @Excel(name = "合同付款方式", width = 15)
    private String paymentMethod;

    @Excel(name = "账期天数", width = 10)
    private String creditDays;

    @Excel(name = "缴费支付方式", width = 15)
    private String paymentMethodForFee;

    @Excel(name = "责任生效日期", format = "yyyy-MM-dd", width = 15)
    private LocalDate effectiveDate;

    @Excel(name = "运输方式", width = 12)
    private String transportTypeText;

    @Excel(name = "报关单号", width = 20)
    private String blank6;

    @Excel(name = "发票号", width = 20)
    private String invoiceNo;

    @Excel(name = "货币代码", width = 10)
    private String currency;

    @Excel(name = "投保金额", width = 15)
    private String insuredAmount;

    @Excel(name = "海关商品代码", width = 15)
    private String hsCode;

    @Excel(name = "业务员姓名/工号", width = 15)
    private String salesmanName;

    @Excel(name = "发票总值(投保+非投保)", width = 20)
    private String totalInvoiceAmount;

    @Excel(name = "是否融资", width = 8)
    private String isFinancing;

    @Excel(name = "买方英文名称", width = 25)
    private String buyerNameEn;

    @Excel(name = "买方中文名称", width = 25)
    private String buyerNameCn;

    @Excel(name = "买方地址", width = 30)
    private String buyerAddress;

    @Excel(name = "买方国别", width = 15)
    private String buyerCountry;

    @Excel(name = "合同号", width = 20)
    private String contractNo;

    @Excel(name = "保户特别说明", width = 20)
    private String customerShortName;

    @Excel(name = "保费付款人(发票抬头)", width = 20)
    private String premiumPayer;

    @Excel(name = "期望承保情况通知书出具日期", width = 25)
    private String expectedInsuranceNoticeDate;

    @Excel(name = "企业买方编号", width = 15)
    private String enterpriseBuyerCode;
}