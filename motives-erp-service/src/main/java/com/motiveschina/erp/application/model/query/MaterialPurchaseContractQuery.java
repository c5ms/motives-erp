package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContractStatus;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchasePurpose;
import com.motiveschina.erp.domain.shared.model.SettlementStatus;
import com.motiveschina.erp.domain.sys.material.MaterialCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "采购合同查询条件")
public class MaterialPurchaseContractQuery {

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "物料大类")
    private MaterialCategory materialCategory;

    @Schema(description = "是否客户指定")
    private Boolean isCustomerSpecified;

    @Schema(description = "采购原因")
    private MaterialPurchasePurpose purpose;

    @Schema(description = "往来账户ID")
    private Long companyId;

    @Schema(description = "合同状态")
    private MaterialPurchaseContractStatus status;

    @Schema(description = "结算状态")
    private SettlementStatus settlementStatus;

    @Schema(description = "合同编号")
    private String no;

    @Schema(description = "是否已有收料单")
    private Boolean hasReceipt;

}

