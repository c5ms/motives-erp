package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 采购开发明细DTO
 */
@Data
@Schema(description = "采购开发明细")
public class MaterialDevDetailDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "物料信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialVo material;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "供应商信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    @Schema(description = "开发类别")
    private String devCategory;

    @Schema(description = "情况说明")
    private String situationDescription;
}