package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.purchase.MaterialRequirementStatus;
import com.motiveschina.erp.domain.shared.no.No;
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
@Schema(description = "物料需求简单信息")
public class MaterialRequirementVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "订单项ID")
    private Long orderItemId;

    @Schema(description = "订单物料ID")
    private Long orderMaterialId;

    @Schema(description = "执行计划ID")
    private Long executionId;

    @Schema(description = "物料类型")
    private MaterialCategory materialCategory;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "用料颜色")
    private String color;

    @Schema(description = "用料尺码")
    private String size;

    @Schema(description = "需求数量")
    private BigDecimal demandQty;

    @Schema(description = "已采数量")
    private BigDecimal acquiredQty;

    @Schema(description = "可采数量")
    private BigDecimal purchasableQty;

    @Schema(description = "状态")
    private MaterialRequirementStatus status;
}
