package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "订舱-标记已订舱")
public class DeliveryBookingMarkBookedCommand {

    @Schema(description = "订舱日期")
    private LocalDate bookedAt;

    @Schema(description = "订舱编号")
    private String bookingNo;

    @Schema(description = "备注")
    private String remark;
}
