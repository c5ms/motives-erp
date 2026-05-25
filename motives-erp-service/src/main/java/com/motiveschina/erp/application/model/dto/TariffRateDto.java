package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Schema(description = "关税税率")
public class TariffRateDto {

    @Schema(description = "ID")
    private Long id;

    @NotBlank(message = "国家不能为空")
    @Size(max = 20, message = "国家编码长度不能超过20个字符")
    @Schema(description = "国家编码")
    private String country;

    @NotNull(message = "生效日期不能为空")
    @Schema(description = "生效日期")
    private LocalDate effectiveDate;

    @NotNull(message = "失效日期不能为空")
    @Schema(description = "失效日期")
    private LocalDate expiryDate;

    @NotBlank(message = "税种名称不能为空")
    @Size(max = 50, message = "税种名称长度不能超过50个字符")
    @Schema(description = "税种名称")
    private String taxType;

    @NotNull(message = "税率不能为空")
    @Schema(description = "税率（小数，如0.13表示13%）")
    private BigDecimal rate;

    @Size(max = 500, message = "备注长度不能超过500个字符")
    @Schema(description = "备注")
    private String remark;
}