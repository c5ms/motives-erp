package com.motiveschina.erp.application.model.command;

import com.motiveschina.erp.domain.core.model.FeeType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "添加自定义费用命令")
public class AddCustomFeeCommand {

    @NotNull(message = "费用类型不能为空")
    @Schema(description = "费用类型")
    private FeeType feeType;

    @Schema(description = "预计金额")
    private BigDecimal expectedAmount;

    @NotNull(message = "实际金额不能为空")
    @DecimalMin(value = "0", inclusive = false, message = "实际金额须大于0")
    @Schema(description = "实际金额")
    private BigDecimal actualAmount;

    @Schema(description = "备注")
    private String remark;
}
