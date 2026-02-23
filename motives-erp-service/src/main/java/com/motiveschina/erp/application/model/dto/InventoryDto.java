package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.inventory.InventoryLocationType;
import com.motiveschina.erp.domain.inventory.InventorySource;
import com.motiveschina.erp.domain.inventory.InventoryStatus;
import com.motiveschina.erp.domain.inventory.InventoryUnitType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "库存")
public class InventoryDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "库存状态")
    private InventoryStatus status;

    @Schema(description = "库存来源")
    private InventorySource source;

    @Schema(description = "库存类型")
    private InventoryUnitType type;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "单价")
    private BigDecimal unitPrice;

    @Schema(description = "位置类型")
    private InventoryLocationType locationType;

    @Schema(description = "工厂ID")
    private Long factoryId;

    @Schema(description = "位置供应商ID")
    private Long locationSupplierId;

    @Schema(description = "总数量")
    private BigDecimal totalQty;

    @Schema(description = "可用数量")
    private BigDecimal availableQty;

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

    @Schema(description = "供应商信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "工厂信息", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo factory;

    @Schema(description = "位置供应商信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo locationSupplier;

    @Schema(description = "大货订单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkOrderVo bulkOrder;

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "物料采购单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialPurchaseOrderVo purchaseOrder;

    @Schema(description = "物料采购单ID")
    private Long purchaseOrderId;


    @Schema(description = "打样单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SampleOrderVo sampleOrder;

    @Schema(description = "打样单ID")
    private Long sampleOrderId;

    @Schema(description = "款号（样衣）")
    private String styleNo;

    @Schema(description = "颜色（样衣）")
    private String color;

    @Schema(description = "尺码（样衣）")
    private String size;

    @Schema(description = "客户简称（样衣）")
    private String customerShortName;


}

