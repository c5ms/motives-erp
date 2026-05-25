package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "入库明细命令")
public class SampleGarmentInboundLineCommand {

    @Schema(description = "ID（更新时必填）")
    private Long id;

    @Schema(description = "颜色")
    private String color;

    @Schema(description = "尺码")
    private String size;

    @Schema(description = "成分")
    private String composition;

    @NotNull(message = "入库数量不能为空")
    @Schema(description = "入库数量（整数）", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer qty;

    @Schema(description = "单价")
    private BigDecimal unitPrice;
}