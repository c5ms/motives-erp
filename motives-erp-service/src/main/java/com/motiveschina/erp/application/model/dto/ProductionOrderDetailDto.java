package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.ProductionRequirementVo;
import com.motiveschina.erp.application.model.vo.SalesOrderItemVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "加工明细")
public class ProductionOrderDetailDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "生产需求ID")
    private Long productionRequirementId;

    @Schema(description = "生产需求")
    private ProductionRequirementVo productionRequirement;

    @Schema(description = "销售订单ID")
    private Long salesOrderId;

    @Schema(description = "销售订单项ID")
    private Long salesOrderItemId;

    @Schema(description = "销售订单项信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SalesOrderItemVo salesOrderItem;

    @Schema(description = "加工数量")
    private BigDecimal quantity;

    @Schema(description = "加工项ID")
    private Long productionOrderItemId;
}
