package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.purchase.order.PurchaseOrderStatus;
import com.motiveschina.erp.domain.purchase.order.PurchasePurpose;
import com.motiveschina.erp.domain.core.model.SettlementStatus;
import com.motiveschina.erp.domain.core.model.MaterialCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "采购单查询条件")
public class PurchaseOrderQuery {

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "物料大类")
    private MaterialCategory materialCategory;

    @Schema(description = "是否客户指定")
    private Boolean isCustomerSpecified;

    @Schema(description = "采购原因")
    private PurchasePurpose purpose;

    @Schema(description = "往来账户ID")
    private Long companyId;

    @Schema(description = "合同状态")
    private PurchaseOrderStatus status;

    @Schema(description = "结算状态")
    private SettlementStatus settlementStatus;

    @Schema(description = "采购单号")
    private String no;

    @Schema(description = "是否已有收料单")
    private Boolean hasReceipt;

}

