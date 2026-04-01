package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "月度汇率汇总（列表行）")
public class MonthlyExchangeRateSummaryDto {

    @Schema(description = "年")
    private Integer year;

    @Schema(description = "月")
    private Integer month;

    @Schema(description = "币种数量")
    private Integer currencyCount;

    @Schema(description = "维护人")
    private String maintainedBy;

    @Schema(description = "维护时间")
    private LocalDateTime maintainedAt;
}
