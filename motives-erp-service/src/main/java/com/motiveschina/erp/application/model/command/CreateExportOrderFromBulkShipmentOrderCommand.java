package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "从出货单创建出口单命令")
public class CreateExportOrderFromBulkShipmentOrderCommand {

    @Schema(description = "备注")
    private String remark;
}
