package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.financial.invoice.InvoiceStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Schema(description = "发票单据")
public class InvoiceDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "状态", accessMode = Schema.AccessMode.READ_ONLY)
    private InvoiceStatus status;

    @Schema(description = "发票编号")
    private String invoiceNo;

    @Schema(description = "发票日期")
    private LocalDate invoiceDate;

    @Schema(description = "购买方名称")
    private String buyName;

    @Schema(description = "购买方编号")
    private String buyNo;

    @Schema(description = "销售方名称")
    private String sellName;

    @Schema(description = "销售方编号")
    private String sellNo;

    @Schema(description = "金额（不含税）")
    private BigDecimal amount;

    @Schema(description = "税额")
    private BigDecimal tax;

    @Schema(description = "税率(%)")
    private BigDecimal taxRate;

    @Schema(description = "明细行")
    private List<InvoiceItemDto> items = new ArrayList<>();

    @Schema(description = "价税合计")
    private BigDecimal totalAmount;

    @Schema(description = "发票已匹配金额")
    private BigDecimal matchedAmount;

    @Schema(description = "发票总余量（金额）")
    private BigDecimal surplusAmount;

    @Schema(description = "备注")
    private String remarks;

    @Schema(description = "文件名")
    private String fileName;

    @Schema(description = "使用明细")
    private List<InvoiceReceiptUsageDetailDto> usageDetails = new ArrayList<>();
}
