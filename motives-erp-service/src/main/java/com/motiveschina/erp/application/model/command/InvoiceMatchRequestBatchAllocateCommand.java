package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@Schema(description = "发票批量分配命令")
public class InvoiceMatchRequestBatchAllocateCommand {

    @NotEmpty(message = "分配明细列表不能为空")
    @Schema(description = "分配明细列表")
    private List<AllocationItem> allocations = new ArrayList<>();

    @Data
    @Schema(description = "分配明细项")
    public static class AllocationItem {

        @NotNull(message = "收料明细ID不能为空")
        @Schema(description = "收料明细ID", required = true)
        private Long materialPurchaseReceiptItemId;

        @NotNull(message = "发票ID不能为空")
        @Schema(description = "发票ID", required = true)
        private Long invoiceId;

        @NotNull(message = "分配金额不能为空")
        @DecimalMin(value = "0.01", message = "分配金额必须大于0")
        @Schema(description = "使用金额(含税)", required = true)
        private BigDecimal usedAmountWithTax;
    }
}