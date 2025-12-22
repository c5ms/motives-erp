package com.motiveschina.erp.application.model.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "物料满足计划查询条件")
public class MaterialScheduleQuery {

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "销售订单ID")
    private Long salesOrderId;

    @Schema(description = "是否已下单")
    private Boolean ordered;

    @Schema(description = "采购订单ID")
    private Long purchaseOrderId;
}
