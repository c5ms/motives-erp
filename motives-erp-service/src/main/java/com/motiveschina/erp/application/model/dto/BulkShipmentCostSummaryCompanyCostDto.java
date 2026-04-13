package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostSummaryCompanyCost.CostType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "付款主体成本明细")
public class BulkShipmentCostSummaryCompanyCostDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "付款主体ID")
    private Long companyId;

    @Schema(description = "付款主体名称")
    private String companyName;

    @Schema(description = "成本类型")
    private CostType costType;

    @Schema(description = "成本金额(原币)")
    private BigDecimal amount;

    @Schema(description = "成本金额(USD)")
    private BigDecimal amountUsd;

    @Schema(description = "原币种")
    private String currency;
}