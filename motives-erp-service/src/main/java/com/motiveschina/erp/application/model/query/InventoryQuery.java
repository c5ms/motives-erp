package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.inventory.InventorySource;
import com.motiveschina.erp.domain.inventory.InventoryStatus;
import com.motiveschina.erp.domain.inventory.InventoryUnitType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "库存查询条件")
public class InventoryQuery {

    @Schema(description = "排除的库存ID，逗号分隔，如 1,2,3")
    private String excludeInventoryIds;

    @Schema(description = "库存状态")
    private InventoryStatus status;

    @Schema(description = "库存来源")
    private InventorySource source;

    @Schema(description = "库存类型")
    private InventoryUnitType type;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "工厂ID")
    private Long factoryId;

    @Schema(description = "是否为空")
    private Boolean empty;

    @Schema(description = "是否共享")
    private Boolean shared;

    @Schema(description = "是否锁定")
    private Boolean locked;

    @Schema(description = "大货订单号")
    private String bulkOrderNo;

    @Schema(description = "款式ID")
    private Long styleId;

    @Schema(description = "物料品名")
    private String materialName;
}

