package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "盘点明细保存项：新增传 stockId+quantity，更新传 itemId+quantity")
public class StockCollateOrderSaveItemDto {
    @Schema(description = "Stock ID，新增时必填")
    private Long stockId;
    @Schema(description = "明细ID，更新数量时必填")
    private Long itemId;
    @Schema(description = "盘点数量")
    private BigDecimal quantity;
}
