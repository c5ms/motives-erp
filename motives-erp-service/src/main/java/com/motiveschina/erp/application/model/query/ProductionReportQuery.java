package com.motiveschina.erp.application.model.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Schema(description = "生产日报查询条件")
@Data
public class ProductionReportQuery {

    @Schema(description = "大货订单 ID")
    private Long bulkOrderId;

    @Schema(description = "合同 ID")
    private Long contractId;

    @Schema(description = "客户 ID")
    private Long customerId;

    @Schema(description = "日报日期起")
    private LocalDate reportDateFrom;

    @Schema(description = "日报日期止")
    private LocalDate reportDateTo;

    @Schema(description = "大货订单号")
    private String bulkOrderNo;

    @Schema(description = "款式ID")
    private Long styleId;

    @Schema(description = "工厂ID")
    private Long factoryId;
}
