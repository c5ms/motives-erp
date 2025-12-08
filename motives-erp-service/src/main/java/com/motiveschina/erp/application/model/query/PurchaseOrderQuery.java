package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.purchase.PurchaseOrderItemType;
import com.motiveschina.erp.domain.purchase.PurchaseOrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "采购单查询条件")
public class PurchaseOrderQuery {

    @Schema(description = "采购单编号")
    private String orderNo;

    @Schema(description = "物料类型")
    private MaterialCategory materialCategory;

    @Schema(description = "采购类型")
    private PurchaseOrderItemType type;

    @Schema(description = "状态")
    private PurchaseOrderStatus status;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "款号")
    private String styleNo;
}
