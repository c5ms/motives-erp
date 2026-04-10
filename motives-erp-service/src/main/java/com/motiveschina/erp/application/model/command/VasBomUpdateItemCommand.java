package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "VAS BOM 物料行更新命令")
public class VasBomUpdateItemCommand {

    @NotNull(message = "物料行ID不能为空")
    @Schema(description = "物料行ID")
    private Long id;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "用料名称")
    private String usageName;

    @NotNull(message = "数量不能为空")
    @Schema(description = "数量")
    @Min(value = 1, message = "数量必须大于0")
    private Integer quantity;

    @Schema(description = "备注")
    private String remark;
}