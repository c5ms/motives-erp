package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "采购结算项调整指令")
public class PurchaseSettlementItemAdjustCommand {

    @Schema(description = "结算项ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    @Schema(description = "结算单价")
    private BigDecimal adjustedPrice;

    @Schema(description = "结算数量")
    private BigDecimal adjustedQuantity;
}


