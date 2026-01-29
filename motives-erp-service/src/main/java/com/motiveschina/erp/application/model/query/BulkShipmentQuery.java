package com.motiveschina.erp.application.model.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "大货出运查询条件")
public class BulkShipmentQuery {

    @Schema(description = "出运单编号")
    private String no;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "发票号")
    private String invoiceNo;
}
