package com.motiveschina.erp.application.model.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "关税税率查询条件")
public class TariffRateQuery {

    @Schema(description = "国家编码")
    private String country;

    @Schema(description = "税种名称")
    private String taxType;

    @Schema(description = "生效日期起")
    private LocalDate effectiveDateFrom;

    @Schema(description = "生效日期止")
    private LocalDate effectiveDateTo;
}