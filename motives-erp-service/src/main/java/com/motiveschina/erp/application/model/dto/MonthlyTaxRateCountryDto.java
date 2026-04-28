package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 税率配置明细 DTO。
 * <p>
 * 按国家和时间段展示税率明细。
 * </p>
 */
@Data
@Schema(description = "税率配置明细")
public class MonthlyTaxRateCountryDto {

    @Schema(description = "国家编码")
    private String country;

    @Schema(description = "生效日期")
    private LocalDate effectiveDate;

    @Schema(description = "失效日期")
    private LocalDate expiryDate;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "税率明细列表")
    private List<TaxRateDto> rates = new ArrayList<>();
}