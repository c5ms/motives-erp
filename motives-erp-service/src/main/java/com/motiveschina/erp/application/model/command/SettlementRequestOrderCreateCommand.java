package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "创建结算单命令")
public class SettlementRequestOrderCreateCommand {

    @NotNull(message = "结算ID不能为空")
    @Schema(description = "结算ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long settlementId;

}
