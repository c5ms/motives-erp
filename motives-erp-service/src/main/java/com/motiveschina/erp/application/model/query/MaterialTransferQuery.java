package com.motiveschina.erp.application.model.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "物料调拨查询条件")
public class MaterialTransferQuery {

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "订单编号")
    private String bulkOrderNo;

    @Schema(description = "调拨交期起")
    private LocalDate deliveryDateFrom;

    @Schema(description = "调拨交期止")
    private LocalDate deliveryDateTo;

    @Schema(description = "库存调拨单ID")
    private Long inventoryTransferOrderId;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "调出位置工厂ID")
    private Long sourceFactoryId;

    @Schema(description = "调入位置工厂ID")
    private Long targetFactoryId;
}

