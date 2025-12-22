package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.ProductionPlanItemVo;
import com.motiveschina.erp.application.model.vo.SalesOrderItemVo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "生产日报项目")
public class ProductionReportItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "日报ID")
    private Long reportId;

    @Schema(description = "生产计划项目ID")
    @NotNull(message = "生产计划项目ID不能为空")
    private Long planItemId;

    @Schema(description = "生产计划项目视图", accessMode = Schema.AccessMode.READ_ONLY)
    private ProductionPlanItemVo planItem;

    @Schema(description = "销售订单明细ID")
    private Long salesOrderItemId;

    @Schema(description = "销售订单明细", accessMode = Schema.AccessMode.READ_ONLY)
    private SalesOrderItemVo salesOrderItem;

    @Schema(description = "生产数量")
    @NotNull(message = "生产数量不能为空")
    @Min(value = 0, message = "生产数量不能为负数")
    private Integer quantity;

    @Schema(description = "B品（残次品）数量")
    @Min(value = 0, message = "B品数量不能为负数")
    private Integer defectiveQuantity;
}