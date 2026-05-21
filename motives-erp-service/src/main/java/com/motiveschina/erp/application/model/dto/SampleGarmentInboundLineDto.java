package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "入库明细")
public class SampleGarmentInboundLineDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "入库单ID")
    private Long orderId;

    @Schema(description = "颜色")
    private String color;

    @Schema(description = "尺码")
    private String size;

    @Schema(description = "成分")
    private String composition;

    @Schema(description = "入库数量")
    private Integer qty;

    @Schema(description = "单价")
    private BigDecimal unitPrice;
}