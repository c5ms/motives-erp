package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@Schema(description = "某年月的汇率明细")
public class MonthlyExchangeRateMonthDto {

    @Schema(description = "年")
    private Integer year;

    @Schema(description = "月")
    private Integer month;

    @Schema(description = "各币种对美元汇率")
    private List<CurrencyExchangeRateDto> rates = new ArrayList<>();
}
