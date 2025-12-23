package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.purchasev2.PurchaseContractStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "采购合同查询条件")
public class PurchaseContractQuery {

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "状态")
    private PurchaseContractStatus status;
}

