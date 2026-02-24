package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "盘点明细保存项：新增传inventoryId+quantity，更新传itemId+quantity")
public class InventoryCollateOrderSaveItemDto {
    @Schema(description = "库存ID，新增时必填")
    private Long inventoryId;
    @Schema(description = "明细ID，更新数量时必填")
    private Long itemId;
    @Schema(description = "盘点数量")
    private BigDecimal quantity;
}
