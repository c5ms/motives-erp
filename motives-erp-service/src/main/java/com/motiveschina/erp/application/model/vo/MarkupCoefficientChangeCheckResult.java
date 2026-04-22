package com.motiveschina.erp.application.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "加价系数变化检查结果")
public class MarkupCoefficientChangeCheckResult {

    @Schema(description = "是否需要确认")
    private Boolean needConfirm;

    @Schema(description = "提示消息")
    private String message;

    @Schema(description = "旧系数")
    private BigDecimal oldCoefficient;

    @Schema(description = "新系数")
    private BigDecimal newCoefficient;

    @Schema(description = "影响的明细数量")
    private Integer affectedCount;

    @Schema(description = "旧汇率（CNY）")
    private BigDecimal oldExchangeRate;

    @Schema(description = "新汇率（CNY）")
    private BigDecimal newExchangeRate;

    @Schema(description = "汇率影响的明细数量")
    private Integer exchangeRateAffectedCount;
}