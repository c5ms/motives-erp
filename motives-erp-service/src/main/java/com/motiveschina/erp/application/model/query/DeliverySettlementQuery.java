package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.financial.SettlementRequestBizType;
import com.motiveschina.erp.domain.financial.SettlementRequestStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "出运结算查询条件")
public class DeliverySettlementQuery {

    @Schema(description = "出运单ID")
    private Long deliveryId;

    @Schema(description = "结算业务类型")
    private List<SettlementRequestBizType> type;

    @Schema(description = "结算状态")
    private SettlementRequestStatus status;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "大货订单号")
    private String bulkOrderNo;

    @Schema(description = "发票号")
    private String invoiceNo;
}
