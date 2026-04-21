package com.motiveschina.erp.application.model.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "客户加价系数查询条件")
public class CustomerMarkupCoefficientQuery {

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "生效日期起")
    private LocalDate effectiveDateFrom;

    @Schema(description = "生效日期止")
    private LocalDate effectiveDateTo;
}