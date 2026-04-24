package com.motiveschina.erp.application.model.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "利润率配置查询条件")
public class ProfitRateQuery {

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "部门ID")
    private Long departmentId;

    @Schema(description = "业务类型")
    private String bizType;

    @Schema(description = "生效日期起")
    private LocalDate effectiveDateFrom;

    @Schema(description = "生效日期止")
    private LocalDate effectiveDateTo;
}