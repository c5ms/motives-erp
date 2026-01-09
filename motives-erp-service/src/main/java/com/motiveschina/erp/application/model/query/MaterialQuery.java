package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.common.material.MaterialStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "物料查询条件")
public class MaterialQuery {

    @Schema(description = "品名")
    private String name;

    @Schema(description = "物料类型")
    private MaterialCategory category;

    @Schema(description = "物料分类")
    private String type;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "供应商品号")
    private String supplierProductNo;

    @Schema(description = "我司品号")
    private String internalMaterialNo;

    @Schema(description = "客户品号")
    private String customerMaterialNo;

    @Schema(description = "状态")
    private MaterialStatus status;
}

