package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Schema(description = "采购检测费统计表")
public class PurchaseTestingFeeReportDto {

    @Schema(description = "明细项列表")
    private List<PurchaseTestingFeeReportItemDto> items;

    @Schema(description = "汇总金额（按币种）")
    private Map<String, BigDecimal> summaryByCurrency;

    @Schema(description = "供应商汇总列表")
    private List<SupplierSummaryItem> supplierSummary;

    @Data
    @Schema(description = "供应商汇总项")
    public static class SupplierSummaryItem {

        @Schema(description = "供应商ID")
        private Long supplierId;

        @Schema(description = "供应商名称")
        private String supplierName;

        @Schema(description = "币种")
        private String currency;

        @Schema(description = "总金额")
        private BigDecimal totalAmount;

        @Schema(description = "占比（百分比）")
        private BigDecimal percentage;

    }

}