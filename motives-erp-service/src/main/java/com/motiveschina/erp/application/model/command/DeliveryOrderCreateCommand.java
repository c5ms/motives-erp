package com.motiveschina.erp.application.model.command;

import com.motiveschina.erp.domain.logistics.core.DeliveryType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "创建货运单指令")
public class DeliveryOrderCreateCommand {

    @NotNull(message = "客户ID不能为空")
    @Schema(description = "客户ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long customerId;

    @Schema(description = "出运物类型")
    private DeliveryType deliveryType;

    @Schema(description = "备注")
    private String remark;
}
