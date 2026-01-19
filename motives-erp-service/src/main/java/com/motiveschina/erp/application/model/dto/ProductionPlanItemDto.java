package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.BulkOrderItemVo;
import com.motiveschina.erp.domain.production.plan.ProductionPlanItemType;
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
public class ProductionPlanItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "生产计划ID")
    private Long planId;

    @Schema(description = "需求类型")
    private ProductionPlanItemType type;

    @Schema(description = "大货订单明细ID")
    private Long bulkOrderItemId;

    @Schema(description = "大货订单明细信息", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkOrderItemVo bulkOrderItem;

    @Schema(description = "需求数量")
    private Integer demand;

    @Schema(description = "已排产")
    private Integer scheduled;

    @Schema(description = "已生产")
    private Integer produced;
}
