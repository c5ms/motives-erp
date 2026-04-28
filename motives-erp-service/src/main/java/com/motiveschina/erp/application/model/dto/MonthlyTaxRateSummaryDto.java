package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 税率配置汇总 DTO。
 * <p>
 * 汇总展示：国家、时间段、税率数量、总税率。
 * </p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "税率配置汇总")
public class MonthlyTaxRateSummaryDto {

    @Schema(description = "国家编码")
    private String country;

    @Schema(description = "生效日期")
    private LocalDate effectiveDate;

    @Schema(description = "失效日期")
    private LocalDate expiryDate;

    @Schema(description = "税率数量")
    private Integer rateCount;

    @Schema(description = "总税率")
    private BigDecimal totalRate;

    @Schema(description = "备注")
    private String remark;
}