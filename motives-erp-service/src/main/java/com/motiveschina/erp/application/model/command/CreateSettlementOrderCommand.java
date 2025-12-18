package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "创建结算单指令")
public class CreateSettlementOrderCommand {

    @NotNull(message = "结算ID不能为空")
    @Schema(description = "结算ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long settlementId;

    @Schema(description = "金额")
    private BigDecimal amount;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "结汇方式")
    private String paymentMethod;

    @Schema(description = "备注")
    private String remark;
}

