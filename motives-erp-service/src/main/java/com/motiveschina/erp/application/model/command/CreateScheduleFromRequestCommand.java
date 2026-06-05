package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "从物料需求创建采购计划命令")
public class CreateScheduleFromRequestCommand {

    @NotNull(message = "物料需求ID不能为空")
    @Schema(description = "物料需求ID")
    private Long requestId;

    @NotNull(message = "物料价格ID不能为空")
    @Schema(description = "物料价格ID")
    private Long materialPriceId;

    @NotNull(message = "采购数量不能为空")
    @DecimalMin(value = "0.01", message = "采购数量必须大于0")
    @Schema(description = "采购数量")
    private BigDecimal purchaseQuantity;

    @Schema(description = "备注")
    private String remark;
}