package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.material.request.MaterialRequestPurpose;
import com.motiveschina.erp.domain.material.request.MaterialRequestQuantity;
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

    @Schema(description = "物料采购单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialPurchaseOrderVo purchaseOrder;

    @Schema(description = "是否采购完成")
    private Boolean isCompleted;

    @Schema(description = "需求目的")
    private MaterialRequestPurpose purpose;

    @Schema(description = "是否客户指定")
    private Boolean isCustomerSpecified;

    @Valid
    @Schema(description = "需求明细")
    private List<MaterialRequestItemDto> items;
}
