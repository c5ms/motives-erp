package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "创建生产核料单")
public class CreateProductionMaterialReturnCommand {

    @Schema(description = "排产ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "排产ID不能为空")
    private Long productionScheduleId;
}
