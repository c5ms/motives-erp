package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.financial.settlement.ProductionSettlementStatus;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "加工费结算单查询条件")
public class ProductionSettlementQuery {

    @Schema(description = "结算单编号")
    private OrderNo no;

    @Schema(description = "关键词搜索")
    private String keyword;

    @Schema(description = "状态")
    private ProductionSettlementStatus status;

    @Schema(description = "合同ID")
    private Long contractId;

    @Schema(description = "合同编号")
    private String contractNo;
}
