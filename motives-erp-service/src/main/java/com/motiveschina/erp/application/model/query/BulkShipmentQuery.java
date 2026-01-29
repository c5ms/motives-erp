package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "大货出运查询条件")
public class BulkShipmentQuery {

    @Schema(description = "出运单编号")
    private String no;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "发票号")
    private String invoiceNo;

    @Schema(description = "出运单类型")
    private BulkShipmentType type;

    @Schema(description = "目的地")
    private String destinationPort;

    @Schema(description = "创建时间开始")
    private LocalDate createAtStart;

    @Schema(description = "创建时间结束")
    private LocalDate createAtEnd;
}
