package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "加工费结算扣补款")
public class ProductionSettlementFeeDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "加工费结算单ID")
    private Long productionSettlementId;

    @Schema(description = "出货单ID")
    private Long shipmentId;

    @Schema(description = "出货单号")
    private String shipmentNo;

    @Schema(description = "费用类型")
    @NotBlank
    private String feeType;

    @Schema(description = "费用金额")
    @NotNull
    private BigDecimal amount;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "是否入成本，默认true")
    private Boolean includeInCost = true;
}