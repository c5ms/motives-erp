package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.plan.delivery.DeliveryPlanStatus;
import com.motiveschina.erp.domain.plan.delivery.DeliveryPlanType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "出货计划查询条件")
public class DeliveryPlanQuery {

    @Schema(description = "销售订单ID")
    private Long orderId;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "计划类型")
    private DeliveryPlanType type;

    @Schema(description = "计划状态")
    private DeliveryPlanStatus status;
}
