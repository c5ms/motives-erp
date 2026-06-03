package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.material.price.MaterialPriceStatus;
import com.motiveschina.erp.domain.material.price.MaterialPriceType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "物料价格查询")
public class MaterialPriceQuery {

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "价格类型")
    private MaterialPriceType priceType;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "状态")
    private MaterialPriceStatus status;
}