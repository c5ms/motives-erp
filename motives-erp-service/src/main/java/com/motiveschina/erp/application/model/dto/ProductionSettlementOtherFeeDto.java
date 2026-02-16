package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "加工结算其他费用明细")
public class ProductionSettlementOtherFeeDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "结算ID")
    private Long settlementId;

    @Schema(description = "费用类型")
    private String feeType;

    @Schema(description = "金额")
    private BigDecimal amount;

    @Schema(description = "费用说明")
    private String otherFeeDesc;

    @Schema(description = "订单编号")
    private String bulkOrderNo;
}

