package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "调拨单确认命令")
public class StockTransferOrderConfirmCommand {

    @Schema(description = "调拨明细的产线分配信息")
    private List<ScheduleAllocationItem> scheduleAllocations;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "调拨明细产线分配项")
    public static class ScheduleAllocationItem {

        @Schema(description = "调拨计划ID")
        private Long scheduleId;

        @Schema(description = "产线物料需求ID")
        private Long productionMaterialRequestId;
    }
}