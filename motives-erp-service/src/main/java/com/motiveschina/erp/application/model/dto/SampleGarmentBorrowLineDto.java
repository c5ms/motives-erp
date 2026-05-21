package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "样衣借出明细")
public class SampleGarmentBorrowLineDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "借样单ID")
    private Long orderId;

    @Schema(description = "库存ID")
    private Long stockId;

    @Schema(description = "库存信息", accessMode = Schema.AccessMode.READ_ONLY)
    private StockDto stock;

    @Schema(description = "借出数量")
    private Integer borrowQty;

    @Schema(description = "已归还数量")
    private Integer returnedQty;

    @Schema(description = "已丢失数量")
    private Integer lostQty;

    @Schema(description = "未归还数量", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer unreturnedQty;
}
