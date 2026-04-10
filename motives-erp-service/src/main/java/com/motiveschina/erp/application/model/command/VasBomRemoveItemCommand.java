package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "VAS BOM 删除物料行命令")
public class VasBomRemoveItemCommand {

    @NotNull(message = "VAS清单ID不能为空")
    @Schema(description = "VAS清单ID")
    private Long vasBomId;

    @NotNull(message = "物料行ID不能为空")
    @Schema(description = "VAS BOM Item ID")
    private Long vasBomItemId;
}

