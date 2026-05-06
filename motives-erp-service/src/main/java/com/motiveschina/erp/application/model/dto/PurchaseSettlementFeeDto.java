package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "结算附加费用")
public class PurchaseSettlementFeeDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "采购结算单ID")
    private Long purchaseSettlementId;

    @Schema(description = "收料单ID")
    private Long materialReceiptId;

    @Schema(description = "收料批次ID")
    private Long itemId;

    @Schema(description = "费用类型")
    @NotBlank
    private String feeType;

    @Schema(description = "费用金额")
    @NotNull
    private BigDecimal amount;

    @Schema(description = "备注")
    private String remark;
}