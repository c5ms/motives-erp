package com.motiveschina.erp.application.model.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "发票登记-选择结算条目查询条件")
public class MaterialPurchaseSettlementPickReceiptItemQuery {

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "合同编号")
    private String contractNo;

    @Schema(description = "收料单编号")
    private String receiptNo;

    @Schema(description = "结算单编号")
    private String settlementNo;

    @Schema(description = "物料关键词（发票名/英文名/供应商品号）")
    private String materialKeyword;

    @Schema(description = "排除的收料条目ID列表")
    private List<Long> excludeItemIds;
}

