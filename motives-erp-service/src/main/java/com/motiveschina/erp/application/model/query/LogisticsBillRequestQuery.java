package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.financial.LogisticsBillRequestFeeType;
import com.motiveschina.erp.domain.financial.LogisticsBillRequestPayeeType;
import com.motiveschina.erp.domain.financial.LogisticsBillRequestStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "物流账单查询条件")
public class LogisticsBillRequestQuery {

    @Schema(description = "账单编号")
    private String no;

    @Schema(description = "收款方ID")
    private Long forwarderId;

    @Schema(description = "费用类型")
    private LogisticsBillRequestFeeType feeType;

    @Schema(description = "收款方类型")
    private LogisticsBillRequestPayeeType payeeType;

    @Schema(description = "是否垫付")
    private Boolean advancePayment;

    @Schema(description = "状态")
    private LogisticsBillRequestStatus status;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "付款状态: UNPAID-未付款, PARTIAL_PAID-部分付款, PAID-已付款")
    private String paymentStatus;
}
