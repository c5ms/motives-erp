package com.motiveschina.erp.application.model.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "物料需求查询条件")
public class MaterialRequestQuery {

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "物料名称")
    private String materialName;

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "大货订单物料ID")
    private Long bulkMaterialId;

    @Schema(description = "是否采购完成")
    private Boolean purchaseCompleted;

    @Schema(description = "大货订单号")
    private String bulkOrderNo;

    @Schema(description = "款式ID")
    private Long styleId;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "采购岗位ID列表")
    private List<Long> positionIds;

    @Schema(description = "物料需求分类")
    private String category;

    @Schema(description = "工厂ID")
    private Long factoryId;

    @Schema(description = "是否就绪")
    private Boolean isReady;
}
