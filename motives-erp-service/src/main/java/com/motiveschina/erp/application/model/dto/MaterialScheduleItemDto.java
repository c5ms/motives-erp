package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.MaterialPlanItemVo;
import com.motiveschina.erp.application.model.vo.SalesOrderItemVo;
import com.motiveschina.erp.application.model.vo.SupplierMaterialVo;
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
@Schema(description = "物料满足计划明细")
public class MaterialScheduleItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "满足计划ID")
    private Long scheduleId;

    @Schema(description = "物料需求计划明细ID")
    private Long planItemId;

    @Schema(description = "物料需求计划明细视图", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialPlanItemVo planItem;

    @Schema(description = "销售订单明细ID")
    private Long salesOrderItemId;

    @Schema(description = "销售订单明细", accessMode = Schema.AccessMode.READ_ONLY)
    private SalesOrderItemVo salesOrderItem;

    @Schema(description = "供应商物料ID")
    private Long supplierMaterialId;

    @Schema(description = "供应商物料信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierMaterialVo supplierMaterial;

    @Schema(description = "满足数量")
    private BigDecimal quantity;

    @Schema(description = "单价")
    private BigDecimal unitPrice;

    @Schema(description = "供应商物料颜色")
    private String supplierMaterialColor;

    @Schema(description = "供应商物料尺码")
    private String supplierMaterialSize;

    @Schema(description = "物料分类")
    private MaterialCategory materialCategory;
}
