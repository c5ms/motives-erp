package com.motiveschina.erp.application.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "物料需求明细视图")
public class MaterialRequestItemVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "需求数量")
    private BigDecimal demandQty;

    @Schema(description = "采购数量")
    private BigDecimal purchaseQty;

    @Schema(description = "调拨数量")
    private BigDecimal transferQty;

    @Schema(description = "待获取数量")
    private BigDecimal pendingQty;

    @Schema(description = "物料单耗")
    private BigDecimal materialConsumption;

}
