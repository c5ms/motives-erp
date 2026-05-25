package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "阿米巴合并成本报表")
public class AmoebaConsolidatedCostReportDto {

    @Schema(description = "报表明细列表")
    private List<AmoebaConsolidatedCostReportItemDto> items;

    @Schema(description = "总数量（汇总）")
    private Integer totalShipQuantity;

    @Schema(description = "$面料费合计")
    private BigDecimal totalFabricFeeUsd;

    @Schema(description = "$辅料费合计")
    private BigDecimal totalAccessoryFeeUsd;

    @Schema(description = "$加工费合计")
    private BigDecimal totalProcessingFeeUsd;

    @Schema(description = "$运输费合计")
    private BigDecimal totalTransportFeeUsd;

    @Schema(description = "$税金合计")
    private BigDecimal totalTaxFeeUsd;

    @Schema(description = "$佣金合计")
    private BigDecimal totalCommissionFeeUsd;

    @Schema(description = "$其他费用合计")
    private BigDecimal totalOtherFeeUsd;

    @Schema(description = "$成本合计")
    private BigDecimal totalCostUsd;

    @Schema(description = "$收汇合计")
    private BigDecimal totalForeignExchangeUsd;

    @Schema(description = "$利润合计")
    private BigDecimal totalProfitUsd;

    @Schema(description = "平均利润率%")
    private BigDecimal avgProfitRate;
}