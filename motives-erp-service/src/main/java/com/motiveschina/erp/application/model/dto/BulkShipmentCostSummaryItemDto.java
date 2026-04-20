package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "走货成本统计明细项")
public class BulkShipmentCostSummaryItemDto {

    @Schema(description = "出货单ID")
    private Long id;

    @Schema(description = "成本单ID")
    private Long shipmentCostId;

    @Schema(description = "成本单ID")
    private Long costId;

    @Schema(description = "成本单号")
    private String costNo;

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

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "出货单ID")
    private Long shipmentId;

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

    @Schema(description = "$物料成本")
    private BigDecimal materialCostUsd;

    @Schema(description = "$加工费")
    private BigDecimal processingCostUsd;

    @Schema(description = "$运输成本")
    private BigDecimal shippingCostUsd;

    @Schema(description = "$总成本")
    private BigDecimal totalCostUsd;

    @Schema(description = "$佣金成本1")
    private BigDecimal commissionCost1Usd;

    @Schema(description = "$佣金成本2")
    private BigDecimal commissionCost2Usd;

    @Schema(description = "$税金分摊")
    private BigDecimal taxCostUsd;

    @Schema(description = "$其他杂费分摊")
    private BigDecimal otherCostUsd;

    @Schema(description = "$物料出口费用分摊")
    private BigDecimal materialExportCostUsd;

    @Schema(description = "$收汇金额")
    private BigDecimal foreignExchangeAmountUsd;

    @Schema(description = "$利润")
    private BigDecimal profitUsd;

    @Schema(description = "利润率%")
    private BigDecimal profitRate;

    @Schema(description = "各主体费用明细")
    private List<BulkShipmentCompanyCostDto> companyCosts;
}