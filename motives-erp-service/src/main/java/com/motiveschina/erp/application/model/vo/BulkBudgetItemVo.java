package com.motiveschina.erp.application.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "预算单明细简单信息")
public class BulkBudgetItemVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "单件加工费")
    private BigDecimal processingFee;

    @Schema(description = "单件运输费")
    private BigDecimal shippingFee;

    @Schema(description = "单件管理费")
    private BigDecimal managementFee;

    @Schema(description = "单件其他费")
    private BigDecimal otherFee;

    @Schema(description = "面料费")
    private BigDecimal fabricFee;

    @Schema(description = "辅料费")
    private BigDecimal accessoryFee;

    @Schema(description = "单件总成本")
    private BigDecimal totalCost;

    @Schema(description = "预算单价")
    private BigDecimal unitPrice;

    @Schema(description = "GP%")
    private BigDecimal gp;

    @Schema(description = "FOB成本")
    private BigDecimal fobCost;

    @Schema(description = "佣金")
    private BigDecimal commission;

    @Schema(description = "税金")
    private BigDecimal tax;

    @Schema(description = "单件利润")
    private BigDecimal unitProfit;
}
