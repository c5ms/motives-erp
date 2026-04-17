package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "走货成本汇总统计")
public class BulkShipmentCostSummaryDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "成本单ID")
    private Long shipmentCostId;

    @Schema(description = "成本合计(USD)")
    private BigDecimal totalCostUsd;

    @Schema(description = "收汇合计(USD)")
    private BigDecimal foreignExchangeAmount;

    @Schema(description = "利润(USD)")
    private BigDecimal profit;

    @Schema(description = "利润率(%)")
    private BigDecimal profitRate;

    @Schema(description = "出货单明细列表")
    private List<BulkShipmentCostSummaryItemDto> items;

    @Schema(description = "所有公司列表（用于动态生成报表列头）")
    private List<String> companyNames;
}