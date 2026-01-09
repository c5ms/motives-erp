package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.inventory.InventoryLocationType;
import com.motiveschina.erp.domain.inventory.InventoryStatus;
import com.motiveschina.erp.domain.inventory.InventoryType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "库存")
public class InventoryDto {

    @Schema(description = "ID")
    private Long id;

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

    @Schema(description = "单价")
    private BigDecimal unitPrice;

    @Schema(description = "位置类型")
    private InventoryLocationType locationType;

    @Schema(description = "工厂ID")
    private Long factoryId;

    @Schema(description = "部门ID")
    private Long departmentId;

    @Schema(description = "仓库ID")
    private Long warehouseId;

    @Schema(description = "位置供应商ID")
    private Long locationSupplierId;

    @Schema(description = "总数量")
    private BigDecimal totalQty;

    @Schema(description = "可用数量")
    private BigDecimal availableQty;

    @Schema(description = "在途数量")
    private BigDecimal pendingQty;

    @Schema(description = "锁定数量")
    private BigDecimal lockedQty;

    @Schema(description = "总价值")
    private BigDecimal totalValue;

    @Schema(description = "是否为空")
    private Boolean empty;

    @Schema(description = "是否共享")
    private Boolean shared;

    @Schema(description = "是否锁定")
    private Boolean locked;

    @Schema(description = "入库时间")
    private LocalDateTime stockInTime;

    @Schema(description = "出库时间")
    private LocalDateTime stockOutTime;

    @Schema(description = "物料信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialVo material;

    @Schema(description = "款式信息", accessMode = Schema.AccessMode.READ_ONLY)
    private StyleVo style;

    @Schema(description = "供应商信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    @Schema(description = "工厂信息", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo factory;

    @Schema(description = "位置供应商信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo locationSupplier;
}

