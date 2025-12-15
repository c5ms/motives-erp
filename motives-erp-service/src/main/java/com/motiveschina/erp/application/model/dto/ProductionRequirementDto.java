package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.SalesOrderItemVo;
import com.motiveschina.erp.application.model.vo.SalesOrderVo;
import com.motiveschina.erp.domain.plan.production.ProductionRequirementType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "生产需求")
public class ProductionRequirementDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "主生产计划ID")
    private Long planId;

    @Schema(description = "需求类型")
    private ProductionRequirementType type;

    @Schema(description = "需求数量")
    private Integer quantity;

    @Schema(description = "销售订单明细ID")
    private Long orderItemId;

    @Schema(description = "销售订单明细信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SalesOrderItemVo salesOrderItem;

    @Schema(description = "待排产")
    private Integer schedulePending;

    @Schema(description = "已排产")
    private Integer scheduleActual;

    @Schema(description = "待生产")
    private Integer productionPending;

    @Schema(description = "已生产")
    private Integer productionActual;
}
