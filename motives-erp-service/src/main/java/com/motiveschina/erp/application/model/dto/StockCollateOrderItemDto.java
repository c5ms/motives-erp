package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "库存盘点单明细")
public class StockCollateOrderItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "Stock ID")
    private Long stockId;

    @Schema(description = "库存信息", accessMode = Schema.AccessMode.READ_ONLY)
    private StockDto stock;

    @Schema(description = "盘点数量")
    private BigDecimal quantity;
}
