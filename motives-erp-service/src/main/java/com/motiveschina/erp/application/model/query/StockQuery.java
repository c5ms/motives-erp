package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.inventory.stock.StockStatus;
import com.motiveschina.erp.domain.inventory.stock.StockType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Set;

@Data
@Schema(description = "库存V2查询条件")
public class StockQuery {

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "工厂ID")
    private Long factoryId;

    @Schema(description = "款式ID")
    private Long styleId;

    @Schema(description = "大货订单号")
    private String bulkOrderNo;

    @Schema(description = "物料品号/编码关键字，模糊匹配")
    private String materialCodeKeyword;

    @Schema(description = "库存状态")
    private StockStatus status;

    @Schema(description = "是否锁定")
    private Boolean locked;

    @Schema(description = "库存类型，多选时用于 queryMaterial")
    private Set<StockType> stockTypes;
}
