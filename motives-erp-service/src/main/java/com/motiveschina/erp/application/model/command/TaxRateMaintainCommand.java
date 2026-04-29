package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 维护税率配置命令。
 * <p>
 * 按国家维护时间段内的税率明细。
 * </p>
 */
@Data
@Schema(description = "维护税率配置")
public class TaxRateMaintainCommand {

    @NotNull
    @Schema(description = "国家编码（如 USA、CHN）")
    private String country;

    @NotNull
    @Schema(description = "生效日期")
    private LocalDate effectiveDate;

    @NotNull
    @Schema(description = "失效日期")
    private LocalDate expiryDate;

    @Schema(description = "备注")
    private String remark;

    @NotEmpty
    @Valid
    @Schema(description = "税率明细列表")
    private List<TaxRateItem> rates;

    @Data
    @Schema(description = "单项税率")
    public static class TaxRateItem {

        @NotNull
        @Schema(description = "税种名称（如：关税、增值税）")
        private String taxType;

        @NotNull
        @Schema(description = "税率（小数，如 0.13 表示 13%）")
        private BigDecimal rate;
    }
}