package com.motiveschina.erp.application.model.command;

import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "创建大货出运单指令")
public class BulkShipmentCreateCommand {

    @NotNull(message = "出运单类型不能为空")
    @Schema(description = "出运单类型", requiredMode = Schema.RequiredMode.REQUIRED)
    private BulkShipmentType type;

    @NotNull(message = "客户ID不能为空")
    @Schema(description = "客户ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long customerId;

    @Schema(description = "发票号")
    private String invoiceNo;

    @Schema(description = "备注")
    private String remark;
}
