package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "预算单")
public class BulkOrderBudgetDto {

    @Schema(description = "单件加工费")
    private BigDecimal processingFee;

    @Schema(description = "单件运输费")
    private BigDecimal shippingFee;

    @Schema(description = "单件管理费")
    private BigDecimal managementFee;

    @Schema(description = "单件其他费")
    private BigDecimal otherFee;

    @Schema(description = "单件总费用")
    private BigDecimal totalFee;

    @Schema(description = "预算单价")
    private BigDecimal unitPrice;

    @Schema(description = "gp")
    private BigDecimal gp;

    @Schema(description = "面料费")
    private BigDecimal fabricFee;

    @Schema(description = "辅料费")
    private BigDecimal accessoryFee;
}
