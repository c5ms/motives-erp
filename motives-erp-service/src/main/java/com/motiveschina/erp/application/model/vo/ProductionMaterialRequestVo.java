package com.motiveschina.erp.application.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "生产物料需求简单信息")
public class ProductionMaterialRequestVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "排产ID")
    private Long scheduleId;

    @Schema(description = "排产信息")
    private ProductionScheduleVo schedule;

    @Schema(description = "工厂ID")
    private Long factoryId;

    @Schema(description = "工厂")
    private FactoryVo factory;

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "大货订单编号")
    private String bulkOrderNo;

    @Schema(description = "大货订单")
    private BulkOrderVo bulkOrder;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "物料信息")
    private MaterialVo material;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "供应商信息")
    private SupplierVo supplier;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户信息")
    private CustomerVo customer;

    @Schema(description = "款式ID")
    private Long styleId;

    @Schema(description = "款式信息")
    private StyleVo style;

    @Schema(description = "需求数量")
    private BigDecimal purchaseDemandQty;

    @Schema(description = "需求数量")
    private BigDecimal productionDemandQty;

    @Schema(description = "已收数量")
    private BigDecimal receivedQty;

    @Schema(description = "是否已齐料")
    private Boolean isReady;

    @Schema(description = "订单物料信息")
    private BulkMaterialVo bulkMaterial;
}
