package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.common.material.SupplierMaterialStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "供应商物料查询条件")
public class SupplierMaterialQuery {

    @Schema(description = "名称")
    private String name;

    @Schema(description = "物料类型")
    private MaterialCategory category;

    @Schema(description = "物料分类")
    private String subcategory;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "物料名称")
    private String materialName;

    @Schema(description = "供应商品号")
    private String supplierProductNo;

    @Schema(description = "状态")
    private SupplierMaterialStatus status;
}
