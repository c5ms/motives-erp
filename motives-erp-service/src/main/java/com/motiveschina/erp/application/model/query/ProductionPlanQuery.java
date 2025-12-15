package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.plan.production.ProductionPlanStatus;
import com.motiveschina.erp.domain.plan.production.ProductionPlanType;
import com.motiveschina.erp.domain.plan.production.ProductionScheduleStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "生产计划查询条件")
public class ProductionPlanQuery {

    @Schema(description = "销售订单ID")
    private Long orderId;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "计划类型")
    private ProductionPlanType type;

    @Schema(description = "排产状态")
    private ProductionScheduleStatus scheduleStatus;

    @Schema(description = "生产状态")
    private ProductionPlanStatus productionStatus;
}
