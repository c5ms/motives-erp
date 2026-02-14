package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "库存日志")
public class InventoryLogDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "库存ID")
    private Long inventoryId;

    @Schema(description = "方向：IN-入库，OUT-出库")
    private String way;

    @Schema(description = "操作类型")
    private String operation;

    @Schema(description = "操作时间")
    private LocalDateTime logTime;

    @Schema(description = "变更数量")
    private BigDecimal changeQty;
}
