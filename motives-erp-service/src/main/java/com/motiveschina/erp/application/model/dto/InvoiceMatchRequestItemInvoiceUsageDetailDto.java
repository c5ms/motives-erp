package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "发票匹配登记明细-发票使用明细")
public class InvoiceMatchRequestItemInvoiceUsageDetailDto {

    @Schema(description = "发票ID")
    private Long invoiceId;

    @Schema(description = "使用发票金额(含税)")
    private BigDecimal usedAmountWithTax;
}

