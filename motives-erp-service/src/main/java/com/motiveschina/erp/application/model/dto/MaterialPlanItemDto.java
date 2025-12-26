package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.SalesOrderItemVo;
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
@Schema(description = "物料需求计划明细")
public class MaterialPlanItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "物料需求计划ID")
    private Long planId;

    @Schema(description = "销售订单明细ID")
    private Long salesOrderItemId;

    @Schema(description = "销售订单明细", accessMode = Schema.AccessMode.READ_ONLY)
    private SalesOrderItemVo salesOrderItem;

    @Schema(description = "需求数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal demandQty;

    @Schema(description = "已获取数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal acquiredQty;

    @Schema(description = "待获取数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal pendingQty;

    @Schema(description = "物料颜色", accessMode = Schema.AccessMode.READ_ONLY)
    private String materialColor;

    @Schema(description = "物料尺码", accessMode = Schema.AccessMode.READ_ONLY)
    private String materialSize;

    @Schema(description = "物料单用量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal materialConsumption;

    @Schema(description = "物料损耗率", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal materialLossRate;

    @Schema(description = "物料分类")
    private MaterialCategory materialCategory;
}
