package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "国内走货成本报表明细项")
public class DomesticShipmentCostReportItemDto {

    @Schema(description = "出货单ID")
    private Long id;

    @Schema(description = "出货单ID")
    private Long shipmentId;

    @Schema(description = "成本单ID")
    private Long shipmentCostId;

    @Schema(description = "成本单ID")
    private Long costId;

    @Schema(description = "成本单号")
    private String costNo;

    @Schema(description = "预算单ID")
    private Long budgetId;

    @Schema(description = "预算单号")
    private String budgetNo;

    @Schema(description = "成本单创建人ID")
    private Long costCreateBy;

    @Schema(description = "成本单创建人姓名")
    private String costCreateByName;

    @Schema(description = "成本单创建人部门")
    private String costCreateByDeptName;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户简称")
    private String customerShortName;

    @Schema(description = "款式ID")
    private Long styleId;

    @Schema(description = "大货款号")
    private String bulkStyleNo;

    @Schema(description = "发票号")
    private String invoiceNo;

    @Schema(description = "订单PO")
    private String orderPo;

    @Schema(description = "走货日期")
    private LocalDate shipDate;

    @Schema(description = "加贸手册号")
    private String emlHead;

    @Schema(description = "工厂名称")
    private String factoryName;

    @Schema(description = "走货数量")
    private Integer shipQuantity;

    @Schema(description = "往来账户名称")
    private String settlementCompanyName;

    @Schema(description = "汇率（格式化字符串）")
    private String exchangeRates;

    @Schema(description = "$面料成本（国内公司美元）")
    private BigDecimal fabricCostUsd;

    @Schema(description = "$辅料成本（国内公司美元）")
    private BigDecimal accessoryCostUsd;

    @Schema(description = "￥面料成本（国内公司）")
    private BigDecimal fabricCostRmb;

    @Schema(description = "￥辅料成本（国内公司）")
    private BigDecimal accessoryCostRmb;

    @Schema(description = "￥去税加工费（国内公司）")
    private BigDecimal processingCostRmbWithoutTax;

    @Schema(description = "￥含税加工费（国内公司）")
    private BigDecimal processingCostRmbWithTax;

    @Schema(description = "￥港杂费（启运港+目的港）")
    private BigDecimal portFeeRmb;

    @Schema(description = "￥运输费")
    private BigDecimal transportFeeRmb;

    @Schema(description = "￥国内成本合计")
    private BigDecimal domesticCostRmb;

    @Schema(description = "$国内成本合计（美元）")
    private BigDecimal domesticCostUsd;
}