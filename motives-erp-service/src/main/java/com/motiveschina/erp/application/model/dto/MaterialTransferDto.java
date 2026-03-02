package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.inventory.InventoryLocationType;
import com.motiveschina.erp.domain.inventory.InventoryTransferOrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Schema(description = "物料调拨")
public class MaterialTransferDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "物料需求 ID")
    private Long requestId;

    @Schema(description = "物料 ID")
    private Long materialId;

    @Schema(description = "物料信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialVo material;

    @Schema(description = "供应商 ID")
    private Long supplierId;

    @Schema(description = "供应商信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    @Schema(description = "客户 ID")
    private Long customerId;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "大货订单 ID")
    private Long bulkOrderId;

    @Schema(description = "大货订单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkOrderVo bulkOrder;

    @Schema(description = "物料采购单 ID")
    private Long purchaseOrderId;

    @Schema(description = "物料采购单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialPurchaseOrderVo purchaseOrder;

    @Schema(description = "款式 ID")
    private Long styleId;

    @Schema(description = "款式信息", accessMode = Schema.AccessMode.READ_ONLY)
    private StyleVo style;

    @Schema(description = "库存 ID")
    private Long inventoryId;

    @Schema(description = "调拨数量")
    private BigDecimal transferQty;

    @Schema(description = "有效数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal effectiveQty;

    @Schema(description = "收料数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal receivedQty;

    @Schema(description = "交期")
    private LocalDate deliveryDate;

    @Schema(description = "原库存工厂")
    private Long originalFactoryId;

    @Schema(description = "原库存工厂信息", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo originalFactory;

    @Schema(description = "收料工厂ID")
    private Long receiveFactoryId;

    @Schema(description = "收料工厂信息", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo receiveFactory;

    @Schema(description = "库存调拨单ID")
    private Long inventoryTransferOrderId;

    @Schema(description = "库存调拨单号", accessMode = Schema.AccessMode.READ_ONLY)
    private String inventoryTransferOrderNo;

    @Schema(description = "库存调拨状态", accessMode = Schema.AccessMode.READ_ONLY)
    private InventoryTransferOrderStatus inventoryTransferOrderStatus;

    @Schema(description = "库存调拨源工厂", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo inventorySourceFactory;

    @Schema(description = "库存调拨目标工厂", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo inventoryTargetFactory;

    @Schema(description = "库存调拨所在位置类型", accessMode = Schema.AccessMode.READ_ONLY)
    private InventoryLocationType locationType;

    @Schema(description = "库存调拨调入到的位置类型", accessMode = Schema.AccessMode.READ_ONLY)
    private InventoryLocationType targetLocationType;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "单价")
    private BigDecimal unitPrice;

    @Schema(description = "备注")
    private String remark;

}
