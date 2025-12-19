package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.MaterialPurchaseItemVo;
import com.motiveschina.erp.application.model.vo.SupplierMaterialVo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "送货通知单项目")
public class MaterialDeliveryNotesItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "采购项目ID")
    @NotNull
    private Long materialPurchaseItemId;

    @Schema(description = "采购项目信息")
    private MaterialPurchaseItemVo materialPurchaseItem;

    @Schema(description = "供应商物料ID")
    private Long supplierMaterialId;

    @Schema(description = "供应商物料信息")
    private SupplierMaterialVo supplierMaterial;

    @Schema(description = "品名")
    private String supplierProductNo;

    @Schema(description = "颜色")
    private String color;

    @Schema(description = "规格")
    private String specification;

    @Schema(description = "成份")
    private String composition;

    @Schema(description = "基本数量")
    private BigDecimal baseQty;

    @Schema(description = "发货数量")
    @NotNull
    private BigDecimal qty;

    @Schema(description = "转换比率")
    private BigDecimal conversionRate;

    @Schema(description = "备注")
    private String remark;
}

