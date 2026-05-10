package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Schema(description = "出库明细")
public class SampleGarmentOutboundItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "出库单ID")
    private Long outboundId;

    @Schema(description = "样衣库存ID")
    private Long stockId;

    @Schema(description = "样衣库存信息", accessMode = Schema.AccessMode.READ_ONLY)
    private StockDto stock;

    @Schema(description = "出库数量")
    private BigDecimal qty;

    @Schema(description = "备注")
    private String remark;
}