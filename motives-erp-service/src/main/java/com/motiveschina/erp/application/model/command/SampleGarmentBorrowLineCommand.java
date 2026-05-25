package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "样衣借出明细命令")
public class SampleGarmentBorrowLineCommand {

    @Schema(description = "ID（更新时必填）")
    private Long id;

    @NotNull(message = "库存不能为空")
    @Schema(description = "库存ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long stockId;

    @NotNull(message = "借出数量不能为空")
    @Schema(description = "借出数量（整数）", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer borrowQty;
}
