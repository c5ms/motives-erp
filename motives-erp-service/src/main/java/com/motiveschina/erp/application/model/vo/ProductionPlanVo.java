package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.plan.production.ProductionPlanStatus;
import com.motiveschina.erp.domain.plan.production.ProductionPlanType;
import com.motiveschina.erp.domain.plan.production.ProductionScheduleStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "生产计划简单信息")
public class ProductionPlanVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "销售订单ID")
    private Long orderId;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "计划类型")
    private ProductionPlanType type;

    @Schema(description = "排产状态")
    private ProductionScheduleStatus scheduleStatus;

    @Schema(description = "生产状态")
    private ProductionPlanStatus productionStatus;

    @Schema(description = "待排产")
    private Integer schedulePending;

    @Schema(description = "已排产")
    private Integer scheduleActual;

    @Schema(description = "待生产")
    private Integer productionPending;

    @Schema(description = "已生产")
    private Integer productionActual;
}
