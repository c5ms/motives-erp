package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "币种汇率")
public class CurrencyExchangeRateDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "汇率（对美元）")
    private BigDecimal rate;

    @Schema(description = "物料成本（原币）")
    private BigDecimal materialCostLocal;

    @Schema(description = "加工成本（原币）")
    private BigDecimal processingCostLocal;

    @Schema(description = "物料成本（美元）")
    private BigDecimal materialCostUsd;

    @Schema(description = "加工成本（美元）")
    private BigDecimal processingCostUsd;

    @Schema(description = "原币合计")
    private BigDecimal totalCostLocal;

    @Schema(description = "美元合计")
    private BigDecimal totalCostUsd;
}