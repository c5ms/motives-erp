package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.SalesOrderItemVo;
import com.motiveschina.erp.domain.plan.delivery.DeliveryRequirementType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "出货需求")
public class DeliveryRequirementDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "出货计划ID")
    private Long planId;

    @Schema(description = "需求类型")
    private DeliveryRequirementType type;

    @Schema(description = "需求数量")
    private Integer quantity;

    @Schema(description = "销售订单明细ID")
    private Long orderItemId;

    @Schema(description = "销售订单明细信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SalesOrderItemVo salesOrderItem;

    @Schema(description = "待出货")
    private Integer deliveryPending;

    @Schema(description = "已出货")
    private Integer deliveryActual;
}
