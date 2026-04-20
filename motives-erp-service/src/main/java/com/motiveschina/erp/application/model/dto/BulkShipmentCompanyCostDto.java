package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCompanyCost.CostType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "出货单各主体费用明细")
public class BulkShipmentCompanyCostDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "出货单ID")
    private Long shipmentId;

    @Schema(description = "往来账户ID")
    private Long companyId;

    @Schema(description = "往来账户名称")
    private String companyName;

    @Schema(description = "费用类型")
    private CostType costType;

    @Schema(description = "金额(原币)")
    private BigDecimal amount;

    @Schema(description = "金额(USD)")
    private BigDecimal amountUsd;

    @Schema(description = "币种")
    private String currency;
}