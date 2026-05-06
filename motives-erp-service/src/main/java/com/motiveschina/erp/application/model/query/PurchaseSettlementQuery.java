package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.financial.settlement.PurchaseSettlementStatus;
import com.motiveschina.erp.domain.core.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "采购结算单查询条件")
public class PurchaseSettlementQuery {

    @Schema(description = "结算单编号")
    private OrderNo no;

    @Schema(description = "关键词")
    private String keyword;

    @Schema(description = "状态")
    private PurchaseSettlementStatus status;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "合同ID")
    private Long contractId;

    @Schema(description = "采购单号")
    private String contractNo;

    @Schema(description = "收料单编号")
    private String receiptNo;
}
