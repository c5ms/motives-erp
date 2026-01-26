package com.motiveschina.erp.application.model.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "大货出运查询条件")
public class BulkShipmentQuery {

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "加工厂ID")
    private Long factoryId;

    @Schema(description = "出货开始日期")
    private LocalDate shipmentDateFrom;

    @Schema(description = "出货结束日期")
    private LocalDate shipmentDateTo;

    @Schema(description = "出货单编号")
    private String no;
}