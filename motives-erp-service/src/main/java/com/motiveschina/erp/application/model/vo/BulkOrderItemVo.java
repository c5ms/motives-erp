package com.motiveschina.erp.application.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "订单项简单信息")
public class BulkOrderItemVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "颜色")
    private String color;

    @Schema(description = "尺码")
    private String size;

    @Schema(description = "总数量")
    private Integer totalQuantity;

    @Schema(description = "已交货数量")
    private Integer deliveredQty;

    @Schema(description = "备注")
    private String remark;
}

