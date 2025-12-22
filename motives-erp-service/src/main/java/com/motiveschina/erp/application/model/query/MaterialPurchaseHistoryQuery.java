package com.motiveschina.erp.application.model.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "物料采购历史查询条件")
public class MaterialPurchaseHistoryQuery {

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "供应商物料ID")
    private Long supplierMaterialId;

    @Schema(description = "销售订单ID")
    private Long salesOrderId;

    @Schema(description = "销售订单项ID")
    private Long salesOrderItemId;

    @Schema(description = "采购单ID")
    private Long materialPurchaseOrderId;

    @Schema(description = "开始日期")
    private LocalDate startDate;

    @Schema(description = "结束日期")
    private LocalDate endDate;
}
