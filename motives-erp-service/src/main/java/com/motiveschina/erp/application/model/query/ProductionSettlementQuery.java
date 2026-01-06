package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.financial.SettlementBizType;
import com.motiveschina.erp.domain.financial.SettlementStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "加工结算查询条件")
public class ProductionSettlementQuery {

    @Schema(description = "加工单ID")
    private Long productionId;

    @Schema(description = "加工单合同号")
    private String productionContractNo;

    @Schema(description = "结算业务类型")
    private List<SettlementBizType> type;

    @Schema(description = "结算状态")
    private SettlementStatus status;
}

