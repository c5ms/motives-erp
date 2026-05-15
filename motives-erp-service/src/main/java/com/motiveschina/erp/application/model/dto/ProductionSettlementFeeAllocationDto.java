package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "加工结算费用分摊明细")
public class ProductionSettlementFeeAllocationDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "加工结算单ID")
    private Long productionSettlementId;

    @Schema(description = "出货单ID")
    private Long shipmentId;

    @Schema(description = "关联费用登记ID")
    private Long otherFeeId;

    @Schema(description = "分摊金额")
    private BigDecimal amount;

    @Schema(description = "备注")
    private String remark;
}