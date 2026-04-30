package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.financial.payment.PaymentRequestBiz;
import com.motiveschina.erp.domain.financial.payment.PaymentRequestStatus;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "付款申请查询条件")
public class PaymentRequestQuery {

    @Schema(description = "单号")
    private OrderNo no;

    @Schema(description = "关键词搜索")
    private String keyword;

    @Schema(description = "业务类型")
    private PaymentRequestBiz biz;

    @Schema(description = "状态")
    private PaymentRequestStatus status;

    @Schema(description = "付款方ID")
    private Long companyId;

    @Schema(description = "收款方-供应商ID")
    private Long supplierId;

    @Schema(description = "收款方-工厂ID")
    private Long factoryId;
}
