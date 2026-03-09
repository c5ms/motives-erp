package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.financial.ShareBillRequestFeeType;
import com.motiveschina.erp.domain.financial.ShareBillRequestPayeeType;
import com.motiveschina.erp.domain.financial.ShareBillRequestStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "共享账单查询条件")
public class ShareBillRequestQuery {

    @Schema(description = "账单编号")
    private String no;

    @Schema(description = "付款方ID")
    private Long companyId;

    @Schema(description = "收款方ID")
    private Long forwarderId;

    @Schema(description = "费用类型")
    private ShareBillRequestFeeType feeType;

    @Schema(description = "收款方类型")
    private ShareBillRequestPayeeType payeeType;

    @Schema(description = "是否垫付")
    private Boolean advancePayment;

    @Schema(description = "状态")
    private ShareBillRequestStatus status;
}

