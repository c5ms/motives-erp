package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.plan.production.ProductionPlanItemType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "生产需求视图")
public class ProductionPlanItemVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "需求类型")
    private ProductionPlanItemType type;

    @Schema(description = "销售订单明细ID")
    private Long salesOrderItemId;

    @Schema(description = "需求数量")
    private Integer demand;

    @Schema(description = "已排产")
    private Integer scheduled;

    @Schema(description = "已生产")
    private Integer produced;
}
