package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "打样排产命令")
public class SampleProductionScheduleCommand {

    @NotNull(message = "打样单ID不能为空")
    @Schema(description = "打样单ID")
    private Long sampleOrderId;

    @Schema(description = "加工厂ID")
    private Long factoryId;

    @Schema(description = "要求交期")
    private LocalDate requiredDeliveryDate;
}
