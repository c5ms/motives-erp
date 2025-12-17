package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.plan.material.MaterialPlanStatus;
import com.motiveschina.erp.domain.plan.material.MaterialPlanType;
import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(description = "物料计划视图")
public class MaterialPlanVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "物料信息")
    private MaterialVo material;

    @Schema(description = "需求数量")
    private BigDecimal demandQty;

    @Schema(description = "已获取数量")
    private BigDecimal acquiredQty;

    @Schema(description = "待获取数量")
    private BigDecimal pendingQty;

    @Schema(description = "状态")
    private MaterialPlanStatus status;

    @Schema(description = "用料ID")
    private Long salesOrderMaterialId;

    @Schema(description = "用料信息")
    private SalesOrderMaterialVo salesOrderMaterial;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户信息")
    private CustomerVo customer;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "计划类型")
    private MaterialPlanType type;

    @Schema(description = "销售订单ID")
    private Long salesOrderId;

    @Schema(description = "销售订单信息")
    private SalesOrderVo salesOrder;

    @Schema(description = "需求明细")
    private List<com.motiveschina.erp.application.model.dto.MaterialRequirementDto> requirements;
}

