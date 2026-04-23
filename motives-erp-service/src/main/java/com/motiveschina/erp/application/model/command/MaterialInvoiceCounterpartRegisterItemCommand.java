package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "物料发票对开登记单明细命令")
public class MaterialInvoiceCounterpartRegisterItemCommand {

    @Schema(description = "ID（更新时必填）")
    private Long id;

    @Schema(description = "物料成本ID")
    private Long materialCostId;

    @Schema(description = "对开金额")
    private BigDecimal counterpartAmount;

    @Schema(description = "备注")
    private String remark;
}