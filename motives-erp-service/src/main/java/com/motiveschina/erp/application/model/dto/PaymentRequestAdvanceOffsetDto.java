package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.shared.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "付款申请-预付款抵扣行")
public class PaymentRequestAdvanceOffsetDto {

    @Schema(description = "行ID")
    private Long id;

    @Schema(description = "预付款付款申请ID")
    private Long advancePaymentRequestId;

    @Schema(description = "预付款关联采购合同ID")
    private Long advanceMaterialPurchaseContractId;

    @Schema(description = "预付款关联加工合同ID")
    private Long advanceProductionContractId;

    @Schema(description = "预付款申请单号")
    private OrderNo advancePaymentNo;

    @Schema(description = "预付款单金额")
    private BigDecimal advancePaymentTotalAmount;

    @Schema(description = "本次抵扣金额")
    private BigDecimal amount;
}
