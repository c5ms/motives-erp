package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "物料采购项")
public class MaterialPurchaseItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "物料计划ID")
    private String materialPlanId;

    @Schema(description = "销售订单ID")
    private Long salesOrderId;

    @Schema(description = "物料类别")
    @NotNull
    private MaterialCategory materialCategory;

    @Schema(description = "采购需求数量")
    private BigDecimal demandQty;

    @Schema(description = "物料采购数量")
    private BigDecimal acquiredQty;

    @Schema(description = "采购订单ID")
    private Long materialPurchaseOrderId;

    @Schema(description = "含税总金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalAmountWithTax;

    @Schema(description = "不含税总金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalAmount;

    @Schema(description = "税额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal taxAmount;

    @Schema(description = "物料采购明细")
    private List<MaterialPurchaseDetailDto> details;
}

