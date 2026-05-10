package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "借样明细")
public class SampleGarmentBorrowItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "借样单ID")
    private Long borrowId;

    @Schema(description = "样衣库存ID")
    private Long stockId;

    @Schema(description = "样衣库存信息", accessMode = Schema.AccessMode.READ_ONLY)
    private StockDto stock;

    @Schema(description = "借出数量")
    private Integer borrowQty;

    @Schema(description = "物流单号")
    private String trackingNumber;

    @Schema(description = "已归还数量")
    private Integer returnedQty;

    @Schema(description = "已丢失数量")
    private Integer lostQty;
}