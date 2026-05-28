package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "从出货单创建订舱委托命令")
public class CreateBookingFromShipmentOrderCommand {

    @NotNull(message = "出货单ID必填")
    @Schema(description = "出货单ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long shipmentOrderId;

    @NotBlank(message = "备注必填")
    @Schema(description = "备注", requiredMode = Schema.RequiredMode.REQUIRED)
    private String remark;
}