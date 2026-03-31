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
}