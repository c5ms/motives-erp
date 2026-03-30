package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Schema(description = "发票匹配登记明细")
public class InvoiceMatchRequestItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "关联收料条目 ID（material_purchase_receipt_item.id）")
    private Long materialPurchaseReceiptItemId;

    @Schema(description = "收料单 ID（material_purchase_receipt.id）")
    private Long materialPurchaseReceiptId;

    @Schema(description = "结算单 ID（material_purchase_settlement.id）")
    private Long materialPurchaseSettlementId;

    @Schema(description = "发票使用明细（发票ID + 使用发票金额(含税)）")
    private List<InvoiceMatchRequestItemInvoiceUsageDetailDto> invoiceDetails = new ArrayList<>();
}
