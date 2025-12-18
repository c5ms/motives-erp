package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.ProductionPlanItemVo;
import com.motiveschina.erp.application.model.vo.SalesOrderItemVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "排产明细")
public class ProductionScheduleItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "排产ID")
    private Long scheduleId;

    @Schema(description = "生产需求ID")
    private Long planItemId;

    @Schema(description = "生产需求视图", accessMode = Schema.AccessMode.READ_ONLY)
    private ProductionPlanItemVo planItem;

    @Schema(description = "销售订单明细ID")
    private Long salesOrderItemId;

    @Schema(description = "销售订单明细", accessMode = Schema.AccessMode.READ_ONLY)
    private SalesOrderItemVo salesOrderItem;

    @Schema(description = "排产数量")
    private Integer quantity;
}
