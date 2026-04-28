package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 单项税率 DTO。
 */
@Data
@Schema(description = "单项税率")
public class TaxRateDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "国家编码")
    private String country;

    @Schema(description = "税种类型（BASE/ADDITIONAL）")
    private String taxCategory;

    @Schema(description = "税种名称")
    private String taxType;

    @Schema(description = "税率（小数）")
    private BigDecimal rate;

    @Schema(description = "生效日期")
    private LocalDate effectiveDate;

    @Schema(description = "失效日期")
    private LocalDate expiryDate;

    @Schema(description = "备注")
    private String remark;
}