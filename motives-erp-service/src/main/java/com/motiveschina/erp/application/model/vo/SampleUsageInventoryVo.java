package com.motiveschina.erp.application.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "可用样衣库存（供领用选择）")
public class SampleUsageInventoryVo {

    @Schema(description = "库存ID")
    private Long inventoryId;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "颜色")
    private String color;

    @Schema(description = "尺码")
    private String size;

    @Schema(description = "可用数量")
    private BigDecimal availableQty;
}
