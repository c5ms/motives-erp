package com.motiveschina.erp.application.model.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "生产日报查询条件")
public class ProductionReportQuery {

    @Schema(description = "生产需求ID")
    private Long planId;

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "合同ID")
    private Long contractId;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "日报日期起")
    private LocalDate reportDateFrom;

    @Schema(description = "日报日期止")
    private LocalDate reportDateTo;
}
