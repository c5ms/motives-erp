package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.financial.SettlementRequestBizType;
import com.motiveschina.erp.domain.financial.SettlementRequestStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "采购结算查询条件")
public class PurchaseSettlementQuery {

    @Schema(description = "采购单ID")
    private Long purchaseId;

    @Schema(description = "采购单合同号")
    private String purchaseContractNo;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "结算业务类型")
    private List<SettlementRequestBizType> type;

    @Schema(description = "结算状态")
    private SettlementRequestStatus status;
}

