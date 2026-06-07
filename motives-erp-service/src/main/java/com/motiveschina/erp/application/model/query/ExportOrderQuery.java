package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.shipment.brokerage.ExportOrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "出口单查询条件")
public class ExportOrderQuery {

    @Schema(description = "委托编号（模糊）")
    private String no;

    @Schema(description = "大货订单号")
    private String bulkOrderNo;

    @Schema(description = "发票号（模糊，匹配关联走货计划）")
    private String invoiceNo;

    @Schema(description = "买方客户ID")
    private Long buyerCustomerId;

    @Schema(description = "最终客户ID")
    private Long finalCustomerId;

    @Schema(description = "启运港")
    private String portOfLoading;

    @Schema(description = "目的港")
    private String portOfDestination;

    @Schema(description = "交付日期起")
private LocalDate exportDateFrom;

    @Schema(description = "出口日期-结束日期")
    private LocalDate exportDateTo;

    @Schema(description = "状态")
    private ExportOrderStatus status;
}
