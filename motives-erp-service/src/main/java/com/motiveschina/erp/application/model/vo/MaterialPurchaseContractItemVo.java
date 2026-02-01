package com.motiveschina.erp.application.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "采购合同项简单信息")
public class MaterialPurchaseContractItemVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "采购合同ID")
    private Long purchaseContractId;

    @Schema(description = "物料采购计划ID")
    private Long purchaseId;

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "订单信息")
    private BulkOrderVo bulkOrder;
}

