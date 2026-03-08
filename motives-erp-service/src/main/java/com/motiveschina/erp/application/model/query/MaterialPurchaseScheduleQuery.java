package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseScheduleStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "物料采购计划查询条件")
public class MaterialPurchaseScheduleQuery {

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "订单编号")
    private String bulkOrderNo;

    @Schema(description = "状态")
    private MaterialPurchaseScheduleStatus status;

    @Schema(description = "交期起")
    private LocalDate deliveryDateFrom;

    @Schema(description = "交期止")
    private LocalDate deliveryDateTo;

    @Schema(description = "款式ID")
    private Long styleId;
}
