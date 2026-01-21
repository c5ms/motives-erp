package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.common.material.MaterialPriceStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "物料价格查询条件")
public class MaterialPriceQuery {

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "物料类型")
    private String type;

    @Schema(description = "供应商品号")
    private String supplierProductNo;

    @Schema(description = "我司品号")
    private String internalMaterialNo;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "状态")
    private MaterialPriceStatus status;

    @Schema(description = "采购币种")
    private String purchaseCurrency;

    @Schema(description = "特价")
    private Boolean specialPrice;

    @Schema(description = "专享")
    private Boolean exclusive;

    @Schema(description = "开票品名")
    private String invoiceName;
}
