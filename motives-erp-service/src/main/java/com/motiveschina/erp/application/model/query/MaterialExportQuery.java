package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.shipment.material.MaterialExportType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "物料出口一览查询条件")
public class MaterialExportQuery {

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "公司主体ID")
    private Long companyId;

    @Schema(description = "收货工厂ID")
    private Long receiveFactoryId;

    @Schema(description = "出口类型")
    private MaterialExportType exportType;

    @Schema(description = "是否到仓")
    private Boolean isStocked;

    @Schema(description = "供应商自报关")
    private Boolean isSupplierSelfDeclaration;
}
