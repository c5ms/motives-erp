package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.shipment.exp.BulkShipmentStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "出货单查询条件")
public class BulkShipmentQuery {

    @Schema(description = "出货单号")
    private String no;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "发票号")
    private String invoiceNo;

    @Schema(description = "运输状态")
    private BulkShipmentStatus status;

    @Schema(description = "创建时间开始")
    private LocalDate createAtStart;

    @Schema(description = "创建时间结束")
    private LocalDate createAtEnd;

    @Schema(description = "排产ID")
    private Long productionScheduleId;

    @Schema(description = "大货订单号")
    private String bulkOrderNo;

    @Schema(description = "款式ID")
    private Long styleId;

    @Schema(description = "是否已做成本")
    private Boolean isCost;
}
