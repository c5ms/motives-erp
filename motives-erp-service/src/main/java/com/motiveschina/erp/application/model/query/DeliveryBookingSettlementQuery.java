package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.financial.settlement.DeliveryBookingSettlementStatus;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "船务费结算单查询条件")
public class DeliveryBookingSettlementQuery {

    @Schema(description = "结算单号")
    private OrderNo no;

    @Schema(description = "状态")
    private DeliveryBookingSettlementStatus status;

    @Schema(description = "付款方ID")
    private Long payerId;

    @Schema(description = "收款方ID")
    private Long payeeId;

    @Schema(description = "出运订舱ID")
    private Long deliveryBookingId;

    @Schema(description = "订舱单号")
    private String deliveryBookingNo;

    @Schema(description = "币种")
    private String currency;
}
