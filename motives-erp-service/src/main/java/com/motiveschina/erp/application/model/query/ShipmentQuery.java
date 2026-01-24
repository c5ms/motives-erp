package com.motiveschina.erp.application.model.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "出货单查询条件")
public class ShipmentQuery {

    @Schema(description = "出货单编号")
    private String no;

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "加工厂ID")
    private Long factoryId;

    @Schema(description = "出货状态")
    private ShipmentStatus status;

    @Schema(description = "出货日期开始")
    private LocalDate shipmentDateFrom;

    @Schema(description = "出货日期结束")
    private LocalDate shipmentDateTo;
}
