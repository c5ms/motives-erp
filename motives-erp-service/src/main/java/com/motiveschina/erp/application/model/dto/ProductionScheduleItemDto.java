package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "排产明细")
public class ProductionScheduleItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "订单明细 ID")
    private Long bulkOrderItemId;

    @Schema(description = "颜色")
    private String color;

    @Schema(description = "尺码")
    private String size;

    @Schema(description = "排产数量")
    private Integer scheduleQty = 0;

    @Schema(description = "订单数量")
    private Integer orderQuantity = 0;

    @Schema(description = "已走货数量")
    private Integer deliveredQty = 0;

}
