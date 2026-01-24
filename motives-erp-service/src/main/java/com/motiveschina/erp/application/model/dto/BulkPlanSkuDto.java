package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "物料清单SKU")
public class BulkPlanSkuDto {

    @Schema(description = "客户订单号")
    private String customerOrderNo;

    @Schema(description = "成衣颜色")
    private String garmentColor;

    @Schema(description = "成衣尺码")
    private String garmentSize;

    @Schema(description = "SKU编码")
    private String code;

    @Schema(description = "总数量")
    private Integer totalQuantity;
}
