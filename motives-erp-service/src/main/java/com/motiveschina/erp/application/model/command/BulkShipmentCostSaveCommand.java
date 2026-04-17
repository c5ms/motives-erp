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

    @Schema(description = "佣金成本1")
    private BigDecimal commissionCost1;

    @Schema(description = "佣金成本2")
    private BigDecimal commissionCost2;

    @Schema(description = "税金成本（美元）")
    private BigDecimal taxCostUsd;

    @Schema(description = "出口报关日期")
    private LocalDate customsDeclarationDate;

    @Schema(description = "其他杂费（美元）")
    private BigDecimal otherCost;

    @Schema(description = "面辅料出口运费(USD)")
    private BigDecimal fabricAccessoryExportFreightUsd;
}