package com.motiveschina.erp.application.model.command;

import com.motiveschina.erp.domain.logistics.order.ShipmentOrderCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "创建出运委托指令")
public class ShipmentOrderCreateCommand {

    @NotNull(message = "客户ID不能为空")
    @Schema(description = "客户ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long customerId;

    @Schema(description = "分类")
    private ShipmentOrderCategory category;

    @Schema(description = "备注")
    private String remark;
}
