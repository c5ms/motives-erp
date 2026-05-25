package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "国外走货成本报表")
public class OverseasShipmentCostReportDto {

    @Schema(description = "报表明细列表")
    private List<OverseasShipmentCostReportItemDto> items;

    @Schema(description = "所有公司列表（用于动态生成报表列头）")
    private List<CompanyDto> companies;

    @Schema(description = "总数量（汇总）")
    private Integer totalShipQuantity;

    @Schema(description = "$物料成本合计")
    private BigDecimal totalMaterialCostUsd;

    @Schema(description = "$加工费合计")
    private BigDecimal totalProcessingCostUsd;

    @Schema(description = "$运输成本合计")
    private BigDecimal totalShippingCostUsd;

    @Schema(description = "$成本合计")
    private BigDecimal totalCostUsd;

    @Schema(description = "$税金合计")
    private BigDecimal totalTaxCostUsd;

    @Schema(description = "$佣金1合计")
    private BigDecimal totalCommissionCost1Usd;

    @Schema(description = "$佣金2合计")
    private BigDecimal totalCommissionCost2Usd;

    @Schema(description = "$其他杂费合计")
    private BigDecimal totalOtherCostUsd;

    @Schema(description = "$收汇合计")
    private BigDecimal totalForeignExchangeUsd;

    @Schema(description = "$利润合计")
    private BigDecimal totalProfitUsd;

    @Schema(description = "平均利润率%")
    private BigDecimal avgProfitRate;
}