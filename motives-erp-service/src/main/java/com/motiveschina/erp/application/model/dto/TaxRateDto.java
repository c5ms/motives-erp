package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.math.BigDecimal;

/**
 * 单项税率 DTO。
 */
@Data
@Schema(description = "单项税率")
public class TaxRateDto {

    @Schema(description = "税种名称")
    private String taxType;

    @Schema(description = "税率（小数）")
    private BigDecimal rate;
}