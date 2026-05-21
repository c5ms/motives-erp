package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "样衣出库单据保存命令")
public class SampleGarmentOutboundCommand {

    @Schema(description = "ID（更新时必填）")
    private Long id;

    @NotNull(message = "仓库不能为空")
    @Schema(description = "仓库ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long warehouseId;

    @Schema(description = "出库原因")
    private String reason;

    @NotNull(message = "出库明细不能为空")
    @Size(min = 1, message = "出库明细至少有一条")
    @Schema(description = "出库明细列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<SampleGarmentOutboundLineCommand> items;
}