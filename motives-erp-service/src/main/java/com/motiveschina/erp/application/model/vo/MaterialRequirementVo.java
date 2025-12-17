package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.plan.material.MaterialRequirementStatus;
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
@Schema(description = "物料需求视图")
public class MaterialRequirementVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "物料计划ID")
    private Long planId;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "用料颜色")
    private String materialColor;

    @Schema(description = "用料尺码")
    private String materialSize;

    @Schema(description = "用料损耗率")
    private BigDecimal materialLossRate;

    @Schema(description = "用料消耗量")
    private BigDecimal materialConsumption;

    @Schema(description = "需求数量")
    private BigDecimal demandQty;

    @Schema(description = "已获取数量")
    private BigDecimal acquiredQty;

    @Schema(description = "待获取数量")
    private BigDecimal pendingQty;

    @Schema(description = "状态")
    private MaterialRequirementStatus status;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "销售订单ID")
    private Long salesOrderId;

    @Schema(description = "销售订单项ID")
    private Long salesOrderItemId;

    @Schema(description = "销售订单项信息")
    private SalesOrderItemVo salesOrderItem;
}

