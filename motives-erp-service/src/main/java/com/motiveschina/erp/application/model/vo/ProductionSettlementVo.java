package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.financial.settlement.ProductionSettlementStatus;
import com.motiveschina.erp.domain.core.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "加工费结算单简要信息")
public class ProductionSettlementVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "结算单编号")
    private OrderNo no;

    @Schema(description = "状态")
    private ProductionSettlementStatus status;
}
