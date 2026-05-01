package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.financial.invoice.InvoiceMatchRequestStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "发票匹配登记查询条件")
public class InvoiceMatchRequestQuery {

    @Schema(description = "单据编号")
    private String no;

    @Schema(description = "供应商 ID")
    private Long supplierId;

    @Schema(description = "状态")
    private InvoiceMatchRequestStatus status;
}
