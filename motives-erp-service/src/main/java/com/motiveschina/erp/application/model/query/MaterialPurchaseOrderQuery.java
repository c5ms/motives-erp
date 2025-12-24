package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.purchase.MaterialPurchaseContractStatus;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseOrderStatus;
import com.motiveschina.erp.domain.purchasev2.PurchasePurpose;
import com.motiveschina.erp.domain.purchasev2.PurchaseType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "物料采购订单查询条件")
public class MaterialPurchaseOrderQuery {

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "自定义合同号")
    private String customContractNo;

    @Schema(description = "状态")
    private MaterialPurchaseOrderStatus status;

    @Schema(description = "合同状态")
    private MaterialPurchaseContractStatus contractStatus;

    @Schema(description = "采购类型")
    private PurchaseType purchaseType;

    @Schema(description = "采购目的")
    private PurchasePurpose purpose;
}

