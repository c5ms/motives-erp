package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.SupplierMaterialVo;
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
@Schema(description = "采购结算明细")
public class PurchaseSettlementItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "结算ID")
    private Long settlementId;

    @Schema(description = "销售订单ID")
    private Long salesOrderId;

    @Schema(description = "采购明细ID")
    private Long purchaseOrderItemId;

    @Schema(description = "已结算数量")
    private BigDecimal settledQuantity;

    @Schema(description = "物料需求ID")
    private Long materialRequirementId;

    @Schema(description = "销售订单明细ID")
    private Long salesOrderItemId;

    @Schema(description = "订单数量")
    private BigDecimal quantity;

    @Schema(description = "订单单价")
    private BigDecimal price;

    @Schema(description = "供应商物料信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierMaterialVo supplierMaterial;

    @Schema(description = "销售订单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SalesOrderVo salesOrder;

    @Schema(description = "结算单明细ID")
    private Long settlementOrderItemId;

    @Schema(description = "结算单价")
    private BigDecimal adjustedPrice;

    @Schema(description = "结算数量")
    private BigDecimal adjustedQuantity;

    @Schema(description = "结算单明细备注")
    private String adjustedRemark;
}

