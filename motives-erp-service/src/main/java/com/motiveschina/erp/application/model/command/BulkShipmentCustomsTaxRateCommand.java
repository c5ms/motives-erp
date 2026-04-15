package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(description = "出货单报关税率保存命令")
public class BulkShipmentCustomsTaxRateCommand {

    @Schema(description = "出货单ID")
    private Long shipmentId;

    @Schema(description = "报关税率(%)")
    private BigDecimal customsTaxRate;
}