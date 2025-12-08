package com.motiveschina.erp.application.model.command;

import com.motiveschina.erp.application.model.dto.SalesOrderBudgetDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "预算保存指令")
public class BudgetSaveCommand {
    private Long salesOrderId;

    private SalesOrderBudgetDto budget;
}
