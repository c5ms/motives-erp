package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "采购单条款更新命令")
public class PurchaseOrderUpdateClauseCommand {

    @Schema(description = "条款ID")
    private Long clauseId;

    @Schema(description = "条款内容")
    private String clauseContent;
}
