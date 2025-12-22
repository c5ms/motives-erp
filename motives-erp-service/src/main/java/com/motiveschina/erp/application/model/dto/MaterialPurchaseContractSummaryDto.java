package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.SupplierMaterialVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "物料采购合同汇总")
public class MaterialPurchaseContractSummaryDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "物料采购单ID")
    private Long materialPurchaseOrderId;

    @Schema(description = "物料采购合同ID")
    private Long materialPurchaseContractId;

    @Schema(description = "供应商物料ID")
    private Long supplierMaterialId;

    @Schema(description = "供应商物料信息")
    private SupplierMaterialVo supplierMaterial;

    @Schema(description = "采购数量")
    private BigDecimal quantity;

    @Schema(description = "采购单价")
    private BigDecimal price;

    @Schema(description = "单位标签")
    private String unitLabel;
}

