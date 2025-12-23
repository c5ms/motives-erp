package com.motiveschina.erp.application.model.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "物料需求计划查询条件")
public class MaterialPlanQueryV2 {

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "物料名称")
    private String materialName;

    @Schema(description = "销售订单ID")
    private Long salesOrderId;

    @Schema(description = "销售订单物料ID")
    private Long salesOrderMaterialId;

    @Schema(description = "是否采购完成")
    private Boolean purchaseCompleted;
}
