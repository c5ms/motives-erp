package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.purchase.PurchaseOrderItemType;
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
@Schema(description = "采购单项")
public class PurchaseOrderItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "物料需求")
    private MaterialRequirementVo requirement;

    @Schema(description = "物料")
    private MaterialVo material;

    @Schema(description = "供应商")
    private SupplierVo supplier;

    @Schema(description = "供应商物料")
    private SupplierMaterialVo supplierMaterial;

    @Schema(description = "订单")
    private SalesOrderVo salesOrder;

    @Schema(description = "订单项")
    private SalesOrderItemVo salesOrderItem;

    @Schema(description = "数量")
    private BigDecimal quantity;

    @Schema(description = "单价")
    private BigDecimal unitPrice;

    @Schema(description = "金额")
    private BigDecimal amount;

    @Schema(description = "采购类型")
    private PurchaseOrderItemType type;

    @Schema(description = "备注")
    private String remark;
}
