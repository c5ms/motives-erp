package com.motiveschina.erp.application.model.command;

import com.motiveschina.erp.domain.core.model.ContainerMode;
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

    @NotBlank(message = "订舱说明必填")
    @Schema(description = "订舱说明", requiredMode = Schema.RequiredMode.REQUIRED)
    private String bookingInstruction;

    @Schema(description = "箱型")
    private String containerType;

    @Schema(description = "箱量")
    private Integer containerQuantity;

    @Schema(description = "箱装")
    private ContainerMode containerMode;
}