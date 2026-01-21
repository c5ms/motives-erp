package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "物料价格保存指令")
public class MaterialPriceSaveCommand {

    @NotNull(message = "物料ID不能为空")
    @Schema(description = "物料ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long materialId;

    @NotNull(message = "价格不能为空")
    @Schema(description = "价格", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal price;

    @Schema(description = "特价")
    private Boolean specialPrice = false;

    @Schema(description = "客户独享标记")
    private Boolean exclusive = false;

    @Schema(description = "客户ID（当exclusive为true时必填）")
    private Long customerId;
}
