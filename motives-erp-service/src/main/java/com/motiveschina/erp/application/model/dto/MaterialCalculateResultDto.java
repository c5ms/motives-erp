package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "物料需求计算结果")
public class MaterialCalculateResultDto {

    @Schema(description = "更新后的VAS清单")
    private VasBomDto vasBom;

    @Schema(description = "物料需求列表")
    private List<MaterialRequestDto> materialRequests;

    public MaterialCalculateResultDto(VasBomDto vasBom, List<MaterialRequestDto> materialRequests) {
        this.vasBom = vasBom;
        this.materialRequests = materialRequests;
    }
}
