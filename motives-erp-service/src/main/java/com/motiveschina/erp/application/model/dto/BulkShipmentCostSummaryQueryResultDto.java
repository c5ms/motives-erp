package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.data.domain.Page;

import java.math.BigDecimal;
import java.util.List;

import com.motiveschina.erp.application.model.dto.CompanyDto;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "走货成本统计查询结果")
public class BulkShipmentCostSummaryQueryResultDto {

    @Schema(description = "分页数据")
    private Page<BulkShipmentCostSummaryItemDto> page;

    @Schema(description = "所有公司列表（用于动态生成报表列头）")
    private List<CompanyDto> companies;

    @Schema(description = "总数量（汇总）")
    private Integer totalShipQuantity;

    @Schema(description = "$物料成本（汇总）")
    private BigDecimal totalMaterialCostUsd;

    @Schema(description = "$加工费（汇总）")
    private BigDecimal totalProcessingCostUsd;

    @Schema(description = "$运输成本（汇总）")
    private BigDecimal totalShippingCostUsd;

    @Schema(description = "$成本合计（汇总）")
    private BigDecimal totalCostUsd;

    @Schema(description = "$收汇合计（汇总）")
    private BigDecimal totalForeignExchange;

    @Schema(description = "$总利润（汇总）")
    private BigDecimal totalProfit;
}