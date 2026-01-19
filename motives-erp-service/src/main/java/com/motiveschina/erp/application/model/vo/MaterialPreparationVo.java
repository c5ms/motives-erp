package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.bulk.material.MaterialPreparationPurpose;
import com.motiveschina.erp.domain.bulk.material.MaterialPreparationStatus;
import com.motiveschina.erp.domain.shared.no.No;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "备料单简单信息")
public class MaterialPreparationVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "备料单号")
    private No no;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "季节")
    private String season;

    @Schema(description = "物料类型")
    private MaterialCategory category;

    @Schema(description = "备料目的")
    private MaterialPreparationPurpose purpose;

    @Schema(description = "状态")
    private MaterialPreparationStatus status;
}
