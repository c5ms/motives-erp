package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.inventory.InventoryStatus;
import com.motiveschina.erp.domain.inventory.InventoryType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "库存查询条件")
public class InventoryQuery {

    @Schema(description = "库存状态")
    private InventoryStatus status;

    @Schema(description = "库存类型")
    private InventoryType type;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "款式ID")
    private Long styleId;

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "采购订单ID")
    private Long purchaseOrderId;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "部门ID")
    private Long departmentId;

    @Schema(description = "工厂ID")
    private Long factoryId;

    @Schema(description = "仓库ID")
    private Long warehouseId;

    @Schema(description = "是否为空")
    private Boolean empty;

    @Schema(description = "是否共享")
    private Boolean shared;

    @Schema(description = "是否锁定")
    private Boolean locked;
}

