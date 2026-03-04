package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "大货订单变更款式命令")
public class BulkOrderChangeStyleCommand {

    @NotNull(message = "大货订单ID不能为空")
    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @NotNull(message = "款式ID不能为空")
    @Schema(description = "款式ID")
    private Long styleId;
}
