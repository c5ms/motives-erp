package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "VAS BOM 清空SKU物料配置命令")
public class VasBomClearSkuCommand {

    @NotNull(message = "VAS清单ID不能为空")
    @Schema(description = "VAS清单ID")
    private Long vasBomId;

    @NotBlank(message = "SKU编码不能为空")
    @Schema(description = "SKU编码")
    private String skuCode;
}

