package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.financial.invoice.InvoiceMatchStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "发票匹配进度")
public class InvoiceMatchProgressDto {

    @Schema(description = "发票总金额")
    private BigDecimal invoiceTotalAmount;

    @Schema(description = "结算总金额")
    private BigDecimal settlementTotalAmount;

    @Schema(description = "已匹配发票总额")
    private BigDecimal matchedInvoiceTotalAmount;

    @Schema(description = "未分配金额（结算金额 - 已匹配金额）")
    private BigDecimal unmatchedAmount;

    @Schema(description = "发票剩余总额（发票金额 - 已匹配金额）")
    private BigDecimal invoiceSurplusAmount;

    @Schema(description = "匹配进度百分比（0-100）")
    private BigDecimal progressPercent;

    @Schema(description = "匹配状态：BALANCED(平衡)/SURPLUS(发票超额)/DEFICIT(发票不足)")
    private InvoiceMatchStatus status;
}
