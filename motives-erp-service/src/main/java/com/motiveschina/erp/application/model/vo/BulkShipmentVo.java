package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentStatus;
import com.motiveschina.erp.domain.core.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "大货出货单简单信息")
public class BulkShipmentVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "出货单号")
    private OrderNo no;

    @Schema(description = "发票号")
    private String invoiceNo;

    @Schema(description = "出货日期")
    private LocalDate shipDate;

    @Schema(description = "最后走货")
    private Boolean isFinal;

    @Schema(description = "出货数量")
    private Integer shipQuantity;

    @Schema(description = "状态")
    private BulkShipmentStatus status;
}
