package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "出货明细")
public class BulkShipmentItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "订单明细ID")
    private Long bulkOrderItemId;

    @Schema(description = "尺码")
    private String size;

    @Schema(description = "颜色")
    private String color;

    @Schema(description = "出货数量")
    private Integer shipQuantity;

    @Schema(description = "备注")
    private String remark;
}