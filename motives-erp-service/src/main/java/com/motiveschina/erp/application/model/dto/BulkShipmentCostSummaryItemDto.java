package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "出货单成本明细统计")
public class BulkShipmentCostSummaryItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "成本单ID")
    private Long costId;

    @Schema(description = "成本单编号")
    private String costNo;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户简称")
    private String customerShortName;

    @Schema(description = "款号ID")
    private Long styleId;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "出货单ID")
    private Long shipmentId;

    @Schema(description = "出口发票号")
    private String invoiceNo;

    @Schema(description = "订单PO号")
    private String orderPo;

    @Schema(description = "船期")
    private LocalDate shipDate;

    @Schema(description = "海关手册号")
    private String emlHead;

    @Schema(description = "加工厂")
    private String factoryName;

    @Schema(description = "数量")
    private Integer shipQuantity;

    @Schema(description = "汇率")
    private BigDecimal exchangeRate;

    @Schema(description = "往来账户")
    private String companyName;

    @Schema(description = "美元面料成本")
    private BigDecimal fabricCostUsd;

    @Schema(description = "面料含税原币")
    private BigDecimal fabricCostOriginal;

    @Schema(description = "面料不含税原币")
    private BigDecimal fabricCostOriginalWithoutTax;

    @Schema(description = "面料币种")
    private String fabricCostCurrency;

    @Schema(description = "美元辅料成本")
    private BigDecimal accessoryCostUsd;

    @Schema(description = "辅料含税原币")
    private BigDecimal accessoryCostOriginal;

    @Schema(description = "辅料不含税原币")
    private BigDecimal accessoryCostOriginalWithoutTax;

    @Schema(description = "辅料币种")
    private String accessoryCostCurrency;

    @Schema(description = "面料成本RMB")
    private BigDecimal fabricCostRmb;

    @Schema(description = "辅料成本RMB")
    private BigDecimal accessoryCostRmb;

    @Schema(description = "加工费RMB")
    private BigDecimal processingCostRmb;

    @Schema(description = "加工费USD")
    private BigDecimal processingCostUsd;

    @Schema(description = "加工含税原币")
    private BigDecimal processingCostOriginal;

    @Schema(description = "加工不含税原币")
    private BigDecimal processingCostOriginalWithoutTax;

    @Schema(description = "加工币种")
    private String processingCostCurrency;

    @Schema(description = "含税加工费RMB")
    private BigDecimal processingCostWithTaxRmb;

    @Schema(description = "美金成本合计")
    private BigDecimal totalUsdCost;

    @Schema(description = "佣金成本1分摊（美元）")
    private BigDecimal commissionCost1Usd;

    @Schema(description = "佣金成本2分摊（美元）")
    private BigDecimal commissionCost2Usd;

    @Schema(description = "人民币成本合计")
    private BigDecimal totalRmbCost;

    @Schema(description = "CIF海运费USD")
    private BigDecimal shippingCostUsd;

    @Schema(description = "国内运费RMB")
    private BigDecimal domesticFreightRmb;

    @Schema(description = "国外运费USD")
    private BigDecimal foreignFreightUsd;

    @Schema(description = "始发港杂费RMB")
    private BigDecimal originPortFeeRmb;

    @Schema(description = "始发港杂费USD")
    private BigDecimal originPortFeeUsd;

    @Schema(description = "目的港杂费RMB")
    private BigDecimal destPortFeeRmb;

    @Schema(description = "目的港杂费USD")
    private BigDecimal destPortFeeUsd;

    @Schema(description = "税金USD")
    private BigDecimal taxCostUsd;

    @Schema(description = "其他费用USD")
    private BigDecimal otherCostUsd;

    @Schema(description = "面辅料出口运费分摊USD")
    private BigDecimal fabricAccessoryExportFreightUsd;

    @Schema(description = "收汇合计USD")
    private BigDecimal foreignExchangeAmountUsd;

    @Schema(description = "利润USD")
    private BigDecimal profitUsd;

    @Schema(description = "利润率")
    private BigDecimal profitRate;

    @Schema(description = "付款主体成本明细")
    private List<BulkShipmentCostSummaryCompanyCostDto> companyCosts;
}