package com.motiveschina.erp.application.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "订单项简单信息")
public class SalesOrderItemVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "颜色")
    private String color;

    @Schema(description = "尺码")
    private String size;

    @Schema(description = "总数量")
    private Integer totalQuantity;

    @Schema(description = "备注")
    private String remark;
}

