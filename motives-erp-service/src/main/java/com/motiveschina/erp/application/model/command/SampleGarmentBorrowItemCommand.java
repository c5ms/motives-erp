package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "借样明细命令")
public class SampleGarmentBorrowItemCommand {

    @Schema(description = "ID（更新时必填）")
    private Long id;

    @NotNull(message = "样衣库存ID不能为空")
    @Schema(description = "样衣库存ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long stockId;

    @NotNull(message = "借出数量不能为空")
    @Schema(description = "借出数量", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer borrowQty;
}