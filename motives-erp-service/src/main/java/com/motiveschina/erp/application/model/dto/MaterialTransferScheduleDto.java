package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.inventory.transfer.MaterialTransferScheduleStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "物料调拨计划")
public class MaterialTransferScheduleDto {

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

    @Schema(description = "物料采购申请单 ID")
    private Long purchaseRequestId;

    @Schema(description = "物料采购申请单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private PurchaseRequestVo purchaseRequest;

    @Schema(description = "款式 ID")
    private Long styleId;

    @Schema(description = "款式信息", accessMode = Schema.AccessMode.READ_ONLY)
    private StyleVo style;

    @Schema(description = "库存 v2 ID，调拨来源库存")
    private Long stockId;

    @Schema(description = "调拨数量")
    private BigDecimal transferQty;

    @Schema(description = "有效数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal effectiveQty;

    @Schema(description = "调拨状态：待入调拨单/已入调拨单/已收料")
    private MaterialTransferScheduleStatus transferStatus;

    @Schema(description = "原库存工厂")
    private Long originalFactoryId;

    @Schema(description = "原库存工厂信息", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo originalFactory;

    @Schema(description = "收料工厂ID")
    private Long receiveFactoryId;

    @Schema(description = "收料工厂信息", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo receiveFactory;

    @Schema(description = "调拨单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private StockTransferOrderVo stockTransferOrder;

    @Schema(description = "产线物料需求ID：调拨单确认时关联")
    private Long productionMaterialRequestId;

    @Schema(description = "产线物料需求信息", accessMode = Schema.AccessMode.READ_ONLY)
    private ProductionMaterialRequestVo productionMaterialRequest;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "单价")
    private BigDecimal unitPrice;

    @Schema(description = "备注")
    private String remark;

}
