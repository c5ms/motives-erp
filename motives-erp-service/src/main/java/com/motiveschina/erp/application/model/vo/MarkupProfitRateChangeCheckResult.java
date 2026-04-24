package com.motiveschina.erp.application.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "成本率变化检查结果")
public class MarkupProfitRateChangeCheckResult {

    @Schema(description = "是否需要确认")
    private Boolean needConfirm;

    @Schema(description = "提示消息")
    private String message;

    @Schema(description = "旧成本率")
    private BigDecimal oldProfitRate;

    @Schema(description = "新成本率")
    private BigDecimal newProfitRate;

    @Schema(description = "成本率影响的明细数量")
    private Integer profitRateAffectedCount;

    @Schema(description = "旧汇率（CNY）")
    private BigDecimal oldExchangeRate;

    @Schema(description = "新汇率（CNY）")
    private BigDecimal newExchangeRate;

    @Schema(description = "汇率影响的明细数量")
    private Integer exchangeRateAffectedCount;
}
