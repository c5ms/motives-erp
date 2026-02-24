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
@Schema(description = "库存盘点单明细")
public class InventoryCollateOrderItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "库存ID")
    private Long inventoryId;

    @Schema(description = "库存信息", accessMode = Schema.AccessMode.READ_ONLY)
    private InventoryDto inventory;

    @Schema(description = "盘点数量")
    private BigDecimal quantity;
}
