package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.MaterialPurchaseOrderVo;
import com.motiveschina.erp.application.model.vo.SalesOrderItemVo;
import com.motiveschina.erp.application.model.vo.SalesOrderVo;
import com.motiveschina.erp.application.model.vo.SupplierMaterialVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.purchase.PurchasePurpose;
import com.motiveschina.erp.domain.purchase.PurchaseType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "物料采购历史")
public class MaterialPurchaseHistoryDto {
    @Schema(description = "ID")
    private Long id;

    @Schema(description = "供应商信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    @Schema(description = "供应商物料信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierMaterialVo supplierMaterial;

    @Schema(description = "物料需求ID")
    private Long materialRequirementId;

    @Schema(description = "采购单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialPurchaseOrderVo materialPurchaseOrder;

    @Schema(description = "采购项ID")
    private Long materialPurchaseItemId;

    @Schema(description = "采购明细ID")
    private Long materialPurchaseDetailId;

    @Schema(description = "销售订单ID")
    private Long salesOrderId;

    @Schema(description = "销售订单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SalesOrderVo salesOrder;

    @Schema(description = "销售订单项ID")
    private Long salesOrderItemId;

    @Schema(description = "销售订单项信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SalesOrderItemVo salesOrderItem;

    @Schema(description = "采购数量")
    private BigDecimal quantity;

    @Schema(description = "采购单价")
    private BigDecimal unitPrice;

    @Schema(description = "采购类型")
    private PurchaseType purchaseType;

    @Schema(description = "采购目的")
    private PurchasePurpose purpose;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "合同编号")
    private String contractNo;

    @Schema(description = "自定义合同号")
    private String customContractNo;

    @Schema(description = "采购日期")
    private LocalDate purchaseDate;
}
