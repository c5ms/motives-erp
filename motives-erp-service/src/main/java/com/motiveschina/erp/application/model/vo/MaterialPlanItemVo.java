package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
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
@Schema(description = "物料需求计划明细视图")
public class MaterialPlanItemVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "需求数量")
    private BigDecimal demandQty;

    @Schema(description = "已获取数量")
    private BigDecimal acquiredQty;

    @Schema(description = "待获取数量")
    private BigDecimal pendingQty;

    @Schema(description = "物料颜色")
    private String materialColor;

    @Schema(description = "物料尺码")
    private String materialSize;

    @Schema(description = "物料单用量")
    private BigDecimal materialConsumption;

    @Schema(description = "物料损耗率")
    private BigDecimal materialLossRate;

    @Schema(description = "物料分类")
    private MaterialCategory materialCategory;
}
