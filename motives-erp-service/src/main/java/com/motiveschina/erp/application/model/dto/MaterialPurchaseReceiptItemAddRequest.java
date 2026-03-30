package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "采购收料条目添加请求")
public class MaterialPurchaseReceiptItemAddRequest {

    @Schema(description = "产线物料需求ID")
    private Long productionMaterialRequestId;

    @Schema(description = "发料数量")
    private BigDecimal dispatchQty;
}