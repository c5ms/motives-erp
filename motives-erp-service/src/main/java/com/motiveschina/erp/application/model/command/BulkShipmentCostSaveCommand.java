package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Schema(description = "走货成本单保存命令")
public class BulkShipmentCostSaveCommand {

    @NotNull(message = "ID不能为空")
    @Schema(description = "ID")
    private Long id;

    @Schema(description = "出运成本")
    private BigDecimal shippingCost;

    @Schema(description = "报关成本")
    private BigDecimal customsCost;

    @Schema(description = "佣金成本")
    private BigDecimal commissionCost;

    @Schema(description = "税金成本（美元）")
    private BigDecimal taxCostUsd;

    @Schema(description = "出口报关日期")
    private LocalDate customsDeclarationDate;

    @Schema(description = "报价GP（毛利，美元）")
    private BigDecimal quotedGp;

    @Schema(description = "预算GP（毛利，美元）")
    private BigDecimal budgetGp;

    @Schema(description = "其他杂费（美元）")
    private BigDecimal otherCost;
}