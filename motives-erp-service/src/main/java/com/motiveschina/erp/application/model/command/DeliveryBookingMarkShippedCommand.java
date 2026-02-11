package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "订舱-标记已出运")
public class DeliveryBookingMarkShippedCommand {

    @Schema(description = "出运日期")
    private LocalDate shippedAt;

    @Schema(description = "备注")
    private String remark;
}
