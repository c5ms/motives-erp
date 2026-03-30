package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "发票使用明细(按收料条目)")
public class InvoiceReceiptUsageDetailDto {

    private Long materialPurchaseSettlementId;

    private Long materialPurchaseReceiptId;

    private Long materialPurchaseReceiptItemId;

    @Schema(description = "使用发票金额(含税)")
    private BigDecimal usedAmountWithTax;

    @Schema(description = "创建时间")
    private LocalDateTime createAt;

    @Schema(description = "结算单号")
    private String settlementNo;

    @Schema(description = "收料单号")
    private String receiptNo;

    @Schema(description = "供应商名称")
    private String supplierName;
}

