package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.*;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(description = "物料需求")
public class MaterialRequestDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本")
    private Long version;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "物料信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialVo material;

    @Schema(description = "供应商 ID", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    @Schema(description = "需求数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal demandQty;

    @Schema(description = "采购数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal purchaseQty;

    @Schema(description = "调拨数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal transferQty;

    @Schema(description = "待获取数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal pendingQty;

    @Schema(description = "大货物料", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkMaterialVo bulkMaterial;

    @Schema(description = "大货物料清单", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkBomVo bulkBom;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "款式 ID")
    private Long styleId;

    @Schema(description = "款式信息", accessMode = Schema.AccessMode.READ_ONLY)
    private StyleVo style;

    @Schema(description = "大货订单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkOrderVo bulkOrder;

    @Schema(description = "物料采购申请单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private PurchaseRequestVo purchaseRequest;

    @Schema(description = "是否采购完成")
    private Boolean isPurchased;

    @Schema(description = "是否客户指定")
    private Boolean isCustomerSpecified;

    @Schema(description = "物料需求分类")
    private String category;

    @Schema(description = "生产需求数量")
    private BigDecimal productionDemandQty;

    @Schema(description = "已领数量")
    private BigDecimal receivedQty;

    @Schema(description = "预计消耗数量")
    private BigDecimal expectedConsumeQty;

    @Schema(description = "预计余量")
    private BigDecimal expectedRemainQty;

    @Schema(description = "实际余量")
    private BigDecimal actualRemainQty;

    @Schema(description = "实际消耗数量")
    private BigDecimal actualConsumeQty;

    @Schema(description = "业务备注")
    private String businessRemark;

    @Schema(description = "工厂备注")
    private String factoryRemark;

    @Schema(description = "用途")
    private String purpose;

    @Schema(description = "大货单耗")
    private BigDecimal productionConsumption;

    @Schema(description = "工厂", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo factory;

    @Schema(description = "是否齐料")
    private Boolean isReady;

    @Schema(description = "采购岗位 ID")
    private Long purchasePositionId;

    @Schema(description = "采购岗位", accessMode = Schema.AccessMode.READ_ONLY)
    private PurchasePositionVo purchasePosition;

    @Valid
    @Schema(description = "需求明细")
    private List<MaterialRequestItemDto> items;
}
