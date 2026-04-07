package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "采购安排收料条目添加请求")
public class MaterialPurchaseScheduleItemAddRequest {

    @Schema(description = "采购安排ID")
    private Long materialPurchaseScheduleId;

    @Schema(description = "收料数量")
    private BigDecimal dispatchQty;
}
