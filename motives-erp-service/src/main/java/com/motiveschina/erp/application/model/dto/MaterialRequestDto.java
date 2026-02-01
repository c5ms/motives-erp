package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.material.request.MaterialRequestPurpose;
import com.motiveschina.erp.domain.material.request.MaterialRequestQuantity;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "物料需求")
public class MaterialRequestDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本")
    private Long version;

    @Schema(description = "物料信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialVo material;

    @Schema(description = "供应商ID", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    @Schema(description = "需求数量")
    private MaterialRequestQuantity quantity ;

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

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "大货订单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkOrderVo bulkOrder;

    @Schema(description = "备料单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialPrepOrderVo preparation;

    @Schema(description = "是否采购完成")
    private Boolean isCompleted;

    @Schema(description = "是否可完成")
    private Boolean isCompletable;

    @Schema(description = "需求目的")
    private MaterialRequestPurpose purpose;

    @Valid
    @Schema(description = "需求明细")
    private List<MaterialRequestItemDto> items;
}
