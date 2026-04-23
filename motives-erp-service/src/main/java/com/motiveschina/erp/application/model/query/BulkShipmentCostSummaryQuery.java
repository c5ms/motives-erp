package com.motiveschina.erp.application.model.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "走货成本汇总统计查询条件")
public class BulkShipmentCostSummaryQuery {

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "款式ID")
    private Long styleId;

    @Schema(description = "成本单编号")
    private String costNo;

    @Schema(description = "船期开始")
    private LocalDate shipDateStart;

    @Schema(description = "船期结束")
    private LocalDate shipDateEnd;

    @Schema(description = "出口发票号")
    private String invoiceNo;

    @Schema(description = "订单PO号")
    private String orderPo;
}