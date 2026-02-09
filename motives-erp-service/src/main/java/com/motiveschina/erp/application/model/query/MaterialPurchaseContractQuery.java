package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.common.material.MaterialSource;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContractSettlementStatus;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContractStatus;
import com.motiveschina.erp.domain.material.request.MaterialRequestPurpose;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "采购合同查询条件")
public class MaterialPurchaseContractQuery {

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "物料大类")
    private MaterialCategory materialCategory;

    @Schema(description = "物料类型")
    private MaterialSource materialSource;

    @Schema(description = "采购原因")
    private MaterialRequestPurpose purpose;

    @Schema(description = "往来账户ID")
    private Long companyProfileId;

    @Schema(description = "合同状态")
    private MaterialPurchaseContractStatus status;

    @Schema(description = "结算状态")
    private MaterialPurchaseContractSettlementStatus settlementStatus;

    @Schema(description = "合同编号")
    private String no;
}

