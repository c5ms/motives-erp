package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "采购结算费用分摊明细")
public class PurchaseSettlementFeeAllocationDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "采购结算单ID")
    private Long purchaseSettlementId;

    @Schema(description = "收料批次ID")
    private Long materialBatchId;

    @Schema(description = "关联费用登记ID")
    private Long otherFeeId;

    @Schema(description = "分摊金额")
    private BigDecimal amount;

    @Schema(description = "备注")
    private String remark;
}