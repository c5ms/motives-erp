package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "物料发票对开登记单明细")
public class MaterialInvoiceCounterpartRegisterItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "物料成本ID")
    private Long materialCostId;

    @Schema(description = "物料成本详情", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkMaterialCostDto materialCost;

    @Schema(description = "对开金额")
    private BigDecimal counterpartAmount;

    @Schema(description = "备注")
    private String remark;
}