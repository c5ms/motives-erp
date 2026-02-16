package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.inventory.InventoryLogOperation;
import com.motiveschina.erp.domain.inventory.InventoryLogWay;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "库存日志")
public class InventoryLogDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "库存ID")
    private Long inventoryId;

    @Schema(description = "方向：IN-入库，OUT-出库")
    private InventoryLogWay way;

    @Schema(description = "操作类型")
    private InventoryLogOperation operation;

    @Schema(description = "操作时间")
    private LocalDateTime logTime;

    @Schema(description = "变更数量")
    private BigDecimal changeQty;
}
