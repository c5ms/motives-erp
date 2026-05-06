package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "发票登记-选择结算单：结算条目（反关联收料单与结算单信息）")
public class PurchaseSettlementPickReceiptItemDto {

    @Schema(description = "收料条目 ID（material_purchase_receipt_item.id）")
    private Long materialBatchId;

    @Schema(description = "结算单 ID（material_purchase_settlement.id）")
    private Long settlementId;

    @Schema(description = "结算单编号")
    private String settlementNo;

    @Schema(description = "收料单 ID（material_purchase_receipt.id）")
    private Long materialReceiptId;

    @Schema(description = "收料单编号")
    private String materialReceiptNo;

    @Schema(description = "合同单号")
    private String contractNo;

    @Schema(description = "条目明细")
    private MaterialBatchDto materialBatch;
}

