package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "样衣出库单办结命令")
public class SampleGarmentOutboundCompleteCommand {

    @NotNull(message = "出库单ID不能为空")
    @Schema(description = "出库单ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    @Schema(description = "快递单号（多个用逗号分隔）", requiredMode = Schema.RequiredMode.REQUIRED)
    private String trackingNos;
}