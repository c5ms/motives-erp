package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "核料单添加走货")
public class AddShipmentsCommand {

    @Schema(description = "核料单ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private Long returnId;

    @Schema(description = "走货ID列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private List<Long> shipmentIds;
}
