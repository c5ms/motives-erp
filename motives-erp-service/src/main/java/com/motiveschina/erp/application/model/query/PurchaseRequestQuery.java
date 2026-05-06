package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.purchase.request.PurchaseRequestStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "物料采购申请单查询条件")
public class PurchaseRequestQuery {

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "款式ID")
    private Long styleId;

    @Schema(description = "状态")
    private PurchaseRequestStatus status;

    @Schema(description = "大货订单号")
    private String bulkOrderNo;
}
