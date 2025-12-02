package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.purchase.MaterialRequirementStatus;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.SalesOrderItemVo;
import com.motiveschina.erp.application.model.vo.SalesOrderVo;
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
@Schema(description = "物料需求")
public class MaterialRequirementDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "订单")
    private SalesOrderVo order;

    @Schema(description = "订单项")
    private SalesOrderItemVo orderItem;

    @Schema(description = "订单物料ID")
    private Long orderMaterialId;

    @Schema(description = "物料")
    private MaterialVo material;

    @Schema(description = "物料类型")
    private MaterialCategory materialCategory;

    @Schema(description = "客户")
    private CustomerVo customer;

    @Schema(description = "用料颜色")
    private String color;

    @Schema(description = "用料尺码")
    private String size;

    @Schema(description = "需求数量")
    private BigDecimal demandQty;

    @Schema(description = "已采数量")
    private BigDecimal purchasedQty;

    @Schema(description = "可采数量")
    private BigDecimal purchasableQty;

    @Schema(description = "状态")
    private MaterialRequirementStatus status;
}

