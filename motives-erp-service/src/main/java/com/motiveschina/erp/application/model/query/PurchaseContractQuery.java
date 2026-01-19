package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.common.material.MaterialSource;
import com.motiveschina.erp.domain.purchase.plan.MaterialPlanPurpose;
import com.motiveschina.erp.domain.purchase.contract.PurchaseContractSettlementStatus;
import com.motiveschina.erp.domain.purchase.contract.PurchaseContractStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "采购合同查询条件")
public class PurchaseContractQuery {

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "物料大类")
    private MaterialCategory materialCategory;

    @Schema(description = "物料类型")
    private MaterialSource materialSource;

    @Schema(description = "采购原因")
    private MaterialPlanPurpose purpose;

    @Schema(description = "往来账户ID")
    private Long companyProfileId;

    @Schema(description = "合同状态")
    private PurchaseContractStatus status;

    @Schema(description = "结算状态")
    private PurchaseContractSettlementStatus settlementStatus;

    @Schema(description = "合同编号")
    private String no;
}

