package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "安排进仓命令")
public class ArrangeWarehouseCommand {

    @NotBlank(message = "进仓编号必填")
    @Schema(description = "进仓编号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String warehouseNo;

    @Schema(description = "进仓地址")
    private String warehouseAddress;
}