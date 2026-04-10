package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "预付款抵扣保存项")
public class PaymentRequestAdvanceOffsetSaveItem {

    @Schema(description = "预付款付款申请ID")
    private Long advancePaymentRequestId;

    @Schema(description = "本次抵扣金额")
    private BigDecimal amount;
}
