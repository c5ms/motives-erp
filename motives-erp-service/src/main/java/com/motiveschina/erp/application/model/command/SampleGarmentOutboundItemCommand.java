package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "出库明细命令")
public class SampleGarmentOutboundItemCommand {

    @Schema(description = "ID（更新时必填）")
    private Long id;

    @NotNull(message = "样衣库存ID不能为空")
    @Schema(description = "样衣库存ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long stockId;

    @NotNull(message = "出库数量不能为空")
    @Schema(description = "出库数量（整数）", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer qty;
}