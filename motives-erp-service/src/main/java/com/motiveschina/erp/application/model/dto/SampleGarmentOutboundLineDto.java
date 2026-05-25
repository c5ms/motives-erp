package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "出库明细")
public class SampleGarmentOutboundLineDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "出库单ID")
    private Long orderId;

    @Schema(description = "库存ID")
    private Long stockId;

    @Schema(description = "库存信息", accessMode = Schema.AccessMode.READ_ONLY)
    private StockDto stock;

    @Schema(description = "出库数量")
    private Integer qty;
}