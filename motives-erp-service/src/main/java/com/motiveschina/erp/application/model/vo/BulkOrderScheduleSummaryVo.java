package com.motiveschina.erp.application.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 大货订单排产汇总
 * 显示订单在各工厂的排产分布情况
 */
@Data
@Schema(description = "大货订单排产汇总")
public class BulkOrderScheduleSummaryVo {

    @Schema(description = "总排产数量")
    private Integer totalScheduleQty;

    @Schema(description = "总生产数量")
    private Integer totalProducedQty;

    @Schema(description = "总发货数量")
    private Integer totalDeliveredQty;

    @Schema(description = "各工厂排产分布")
    private List<FactorySummary> factories;

    @Data
    @Schema(description = "工厂排产汇总")
    public static class FactorySummary {

        @Schema(description = "工厂ID")
        private Long factoryId;

        @Schema(description = "工厂简称")
        private String factoryName;

        @Schema(description = "排产数量")
        private Integer scheduleQty;

        @Schema(description = "排产状态")
        private String status;
    }
}