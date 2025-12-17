package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.ProductionPlanVo;
import com.motiveschina.erp.application.model.vo.SalesOrderVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "加工项")
public class ProductionOrderItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "生产计划ID")
    private Long productionPlanId;

    @Schema(description = "销售订单ID")
    private Long salesOrderId;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "加工单ID")
    private Long productionOrderId;

    @Schema(description = "生产计划信息", accessMode = Schema.AccessMode.READ_ONLY)
    private ProductionPlanVo productionPlan;

    @Schema(description = "销售订单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SalesOrderVo salesOrder;

    @Schema(description = "加工明细")
    private List<ProductionOrderDetailDto> details;
}
