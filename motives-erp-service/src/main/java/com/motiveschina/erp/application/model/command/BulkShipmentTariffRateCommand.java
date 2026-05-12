package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "出货单关税税率保存命令")
public class BulkShipmentTariffRateCommand {

    @Schema(description = "出货单ID")
    private Long shipmentId;

    @Schema(description = "关税税率(%)")
    private BigDecimal tariffRate;
}