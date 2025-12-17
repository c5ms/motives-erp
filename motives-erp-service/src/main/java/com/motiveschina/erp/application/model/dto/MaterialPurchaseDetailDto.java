package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.SalesOrderItemVo;
import com.motiveschina.erp.application.model.vo.SalesOrderVo;
import com.motiveschina.erp.application.model.vo.SupplierMaterialVo;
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
@Schema(description = "物料采购明细")
public class MaterialPurchaseDetailDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "物料需求ID")
    private Long materialRequirementId;

    @Schema(description = "销售订单ID")
    private Long salesOrderId;

    @Schema(description = "销售订单明细ID")
    private Long salesOrderItemId;

    @Schema(description = "销售订单项信息")
    private SalesOrderItemVo salesOrderItem;

    @Schema(description = "销售订单信息")
    private SalesOrderVo salesOrder;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "物料信息")
    private MaterialVo material;

    @Schema(description = "供应商物料ID")
    private Long supplierMaterialId;

    @Schema(description = "供应商物料信息")
    private SupplierMaterialVo supplierMaterial;

    @Schema(description = "采购数量")
    private BigDecimal quantity;

    @Schema(description = "采购单价")
    private BigDecimal price;

    @Schema(description = "需求数量")
    private BigDecimal demandQty;

    @Schema(description = "已采数量")
    private BigDecimal acquiredQty;

    @Schema(description = "待采数量")
    private BigDecimal pendingQty;

    @Schema(description = "采购项ID")
    private Long materialPurchaseItemId;
}

