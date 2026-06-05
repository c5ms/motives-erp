package com.motiveschina.erp.application.model.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "可下单物料需求查询条件")
public class AvailableMaterialRequestQuery {

    @Schema(description = "是否包含已采购物料")
    private Boolean includePurchased;

    @Schema(description = "客户订单号(PO号)")
    private String po;

    @Schema(description = "客户子单号(PO Item)")
    private String poItem;

    @Schema(description = "款式ID")
    private Long styleId;

    @Schema(description = "工厂ID")
    private Long factoryId;
}