package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.financial.SettlementBizType;
import com.motiveschina.erp.domain.financial.SettlementStatus;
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

    @Schema(description = "结算业务类型")
    private List<SettlementBizType> type;

    @Schema(description = "结算状态")
    private SettlementStatus status;
}

