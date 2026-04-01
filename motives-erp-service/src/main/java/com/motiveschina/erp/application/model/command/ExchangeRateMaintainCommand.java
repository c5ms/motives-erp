package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(description = "维护月度汇率")
public class ExchangeRateMaintainCommand {

    @NotNull
    @Schema(description = "年")
    private Integer year;

    @NotNull
    @Schema(description = "月")
    private Integer month;

    @NotEmpty
    @Valid
    @Schema(description = "币种汇率列表")
    private List<CurrencyRateItem> rates;

    @Data
    @Schema(description = "单币种汇率")
    public static class CurrencyRateItem {

        @NotNull
        @Schema(description = "币种编码")
        private String currency;

        @NotNull
        @Schema(description = "对美元汇率")
        private BigDecimal rate;
    }
}
