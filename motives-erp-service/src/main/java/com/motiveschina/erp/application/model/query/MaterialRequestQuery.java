package com.motiveschina.erp.application.model.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "物料需求查询条件")
public class MaterialRequestQuery {

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "物料名称")
    private String materialName;

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "大货订单物料ID")
    private Long bulkMaterialId;

    @Schema(description = "是否采购完成")
    private Boolean purchaseCompleted;
}
