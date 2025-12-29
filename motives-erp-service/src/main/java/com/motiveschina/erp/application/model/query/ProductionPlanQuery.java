package com.motiveschina.erp.application.model.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "生产计划查询条件")
public class ProductionPlanQuery {

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "是否排产完成")
    private Boolean scheduleCompleted;

    @Schema(description = "是否生产完成")
    private Boolean productionCompleted;
}
