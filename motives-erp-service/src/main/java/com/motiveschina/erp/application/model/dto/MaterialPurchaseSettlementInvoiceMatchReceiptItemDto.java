package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@Schema(description = "采购结算单-已匹配发票登记条目（字段与选择结算条目一致，外加匹配信息）")
public class MaterialPurchaseSettlementInvoiceMatchReceiptItemDto {

    @Schema(description = "发票登记单ID")
    private Long requestId;

    @Schema(description = "发票登记单号")
    private String requestNo;

    @Schema(description = "匹配明细ID")
    private Long matchItemId;

    @Schema(description = "结算单编号")
    private String settlementNo;

    @Schema(description = "收料单编号")
    private String receiptNo;

    @Schema(description = "合同单号")
    private String contractNo;

    @Schema(description = "收料条目ID")
    private Long receiptItemId;

    @Schema(description = "条目明细")
    private MaterialPurchaseReceiptItemDto item;

    @Schema(description = "发票使用明细-发票ID列表")
    private List<Long> invoiceDetails = new ArrayList<>();
}

