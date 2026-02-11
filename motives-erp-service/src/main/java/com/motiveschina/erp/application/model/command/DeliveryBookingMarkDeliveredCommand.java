package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "订舱-标记已送达")
public class DeliveryBookingMarkDeliveredCommand {

    @Schema(description = "送达日期")
    private LocalDate deliveredAt;

    @Schema(description = "备注")
    private String remark;
}
