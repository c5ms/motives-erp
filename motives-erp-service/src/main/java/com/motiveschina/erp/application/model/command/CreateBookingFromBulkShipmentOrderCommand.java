package com.motiveschina.erp.application.model.command;

import com.motiveschina.erp.domain.core.model.ContainerMode;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "从出货单创建订舱委托命令")
public class CreateBookingFromBulkShipmentOrderCommand {

    @NotNull(message = "出运单ID必填")
    @Schema(description = "出运单ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long bulkShipmentOrderId;

    @NotBlank(message = "订舱说明必填")
    @Schema(description = "订舱说明", requiredMode = Schema.RequiredMode.REQUIRED)
    private String bookingInstruction;

    @Schema(description = "箱型")
    private String containerType;

    @Schema(description = "箱量")
    private Integer containerQuantity;

    @Schema(description = "箱装")
    private ContainerMode containerMode;

    @Schema(description = "启运港")
    private String portOfLoading;

    @Schema(description = "目的港")
    private String portOfDestination;

    @Schema(description = "通知方")
    private String notifier;

    @Schema(description = "收货方（覆盖默认值）")
    private String consignee;

    @Schema(description = "收货方英文（覆盖默认值）")
    private String consigneeEn;

    @Schema(description = "收货方地址（覆盖默认值）")
    private String consigneeAddress;
}
