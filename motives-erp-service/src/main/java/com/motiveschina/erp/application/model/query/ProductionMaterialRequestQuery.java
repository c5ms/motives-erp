package com.motiveschina.erp.application.model.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "生产物料需求查询条件")
public class ProductionMaterialRequestQuery {

    @Schema(description = "工厂ID")
    private Long factoryId;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "款式ID")
    private Long styleId;

    @Schema(description = "订单编号")
    private String bulkOrderNo;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "是否齐料")
    private Boolean isReady;
}