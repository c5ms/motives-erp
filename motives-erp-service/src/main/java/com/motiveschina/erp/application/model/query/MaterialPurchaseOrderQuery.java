package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.material.order.MaterialPurchaseOrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "物料采购单查询条件")
public class MaterialPurchaseOrderQuery {

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "款式ID")
    private Long styleId;

    @Schema(description = "状态")
    private MaterialPurchaseOrderStatus status;

    @Schema(description = "大货订单号")
    private String bulkOrderNo;
}
