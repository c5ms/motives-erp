package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "国内走货成本报表")
public class DomesticShipmentCostReportDto {

    @Schema(description = "报表明细列表")
    private List<DomesticShipmentCostReportItemDto> items;

    @Schema(description = "总数量（汇总）")
    private Integer totalShipQuantity;

    @Schema(description = "￥面料成本合计")
    private BigDecimal totalFabricCostRmb;

    @Schema(description = "￥辅料成本合计")
    private BigDecimal totalAccessoryCostRmb;

    @Schema(description = "￥加工费合计")
    private BigDecimal totalProcessingCostRmb;

    @Schema(description = "￥港杂费合计")
    private BigDecimal totalPortFeeRmb;

    @Schema(description = "￥运输费合计")
    private BigDecimal totalTransportFeeRmb;

    @Schema(description = "￥国内成本合计")
    private BigDecimal totalDomesticCostRmb;

    @Schema(description = "$国内成本合计")
    private BigDecimal totalDomesticCostUsd;
}