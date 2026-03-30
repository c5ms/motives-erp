package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "走货成本单保存命令")
public class BulkShipmentCostSaveCommand {

    @NotNull(message = "ID不能为空")
    @Schema(description = "ID")
    private Long id;

    @Schema(description = "加工成本")
    private BigDecimal processingCost;

    @Schema(description = "出运成本")
    private BigDecimal shippingCost;

    @Schema(description = "报关成本")
    private BigDecimal customsCost;

    @Schema(description = "佣金成本")
    private BigDecimal commissionCost;
}