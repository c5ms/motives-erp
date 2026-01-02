package com.motiveschina.erp.application.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "采购合同项简单信息")
public class PurchaseContractItemVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "采购合同ID")
    private Long purchaseContractId;

    @Schema(description = "物料计划ID")
    private Long scheduleId;

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "订单信息")
    private BulkOrderVo bulkOrder;
}

