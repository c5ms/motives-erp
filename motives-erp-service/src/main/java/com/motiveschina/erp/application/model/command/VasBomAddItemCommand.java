package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "VAS BOM 为SKU添加物料命令")
public class VasBomAddItemCommand {

    @NotNull(message = "VAS清单ID不能为空")
    @Schema(description = "VAS清单ID")
    private Long vasBomId;

    @NotBlank(message = "SKU编码不能为空")
    @Schema(description = "SKU编码")
    private String skuCode;

    @NotNull(message = "物料ID不能为空")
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

    public BigDecimal getQuantityAsDecimal() {
        return BigDecimal.valueOf(quantity);
    }
}

