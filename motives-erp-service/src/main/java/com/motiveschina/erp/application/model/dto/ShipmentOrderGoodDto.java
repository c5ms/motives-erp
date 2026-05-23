package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.motiveschina.erp.domain.core.model.GoodType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "出货单商品明细")
public class ShipmentOrderGoodDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "出货单ID")
    private Long shipmentOrderId;

    @Schema(description = "货物类型")
    private GoodType goodType;

    @Schema(description = "包装单位")
    private String packingUnit;

    @Schema(description = "预计数量")
    private Integer estimatedQty;

    @Schema(description = "预计重量")
    private BigDecimal estimatedWeight;

    @Schema(description = "预计体积")
    private BigDecimal estimatedVolume;

    @Schema(description = "实际数量")
    private Integer actualQty;

    @Schema(description = "实际重量")
    private BigDecimal actualWeight;

    @Schema(description = "实际体积")
    private BigDecimal actualVolume;

    @Schema(description = "是否已到仓")
    private Boolean isStocked;
}
