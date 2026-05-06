package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.financial.settlement.PurchaseSettlementStatus;
import com.motiveschina.erp.domain.core.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "采购结算单简单信息")
public class PurchaseSettlementVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "结算单编号")
    private OrderNo no;

    @Schema(description = "状态")
    private PurchaseSettlementStatus status;

    @Schema(description = "结算总金额")
    private BigDecimal totalSettledAmount;
}
