package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "订舱-标记已齐货")
public class DeliveryBookingMarkCargoReadyCommand {

    @Schema(description = "齐货日期")
    private LocalDate cargoReadyAt;

    @Schema(description = "备注")
    private String remark;
}
