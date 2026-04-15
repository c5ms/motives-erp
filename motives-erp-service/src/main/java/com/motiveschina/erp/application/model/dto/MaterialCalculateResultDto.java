package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "物料需求计算结果")
public class MaterialCalculateResultDto {

    @Schema(description = "更新后的VAS清单")
    private VasBomDto vasBom;

    @Schema(description = "采购物料需求列表")
    private List<MaterialRequestDto> materialRequests;

    @Schema(description = "生产物料需求列表")
    private List<ProductionMaterialRequestDto> productionMaterialRequests;

    public MaterialCalculateResultDto(VasBomDto vasBom, List<MaterialRequestDto> materialRequests, List<ProductionMaterialRequestDto> productionMaterialRequests) {
        this.vasBom = vasBom;
        this.materialRequests = materialRequests;
        this.productionMaterialRequests = productionMaterialRequests;
    }

    public MaterialCalculateResultDto(VasBomDto vasBom, List<MaterialRequestDto> materialRequests) {
        this(vasBom, materialRequests, null);
    }
}