package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "成衣发票对开明细保存命令")
public class GarmentInvoiceCounterpartItemSaveCommand {

    @Schema(description = "明细ID")
    private Long id;

    @Schema(description = "对开金额")
    private BigDecimal counterpartAmount;

    @Schema(description = "备注")
    private String remark;
}