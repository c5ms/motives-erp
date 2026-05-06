package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@Schema(description = "采购结算条目结算命令")
public class PurchaseSettlementItemSettleCommand {

    @NotNull(message = "结算单ID不能为空")
    @Schema(description = "结算单ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long settlementId;

    @Valid
    @NotEmpty(message = "结算条目列表不能为空")
    @Schema(description = "结算条目列表")
    private List<Item> items = new ArrayList<>();

    @Data
    @Schema(description = "结算条目")
    public static class Item {

        @NotNull(message = "物料批次ID不能为空")
        @Schema(description = "物料批次ID", requiredMode = Schema.RequiredMode.REQUIRED)
        private Long materialBatchId;

        @NotNull(message = "结算数量不能为空")
        @Schema(description = "结算数量", requiredMode = Schema.RequiredMode.REQUIRED)
        private BigDecimal settledQty;

        @NotNull(message = "结算单价不能为空")
        @Schema(description = "结算单价", requiredMode = Schema.RequiredMode.REQUIRED)
        private BigDecimal settledUnitPrice;

        @Schema(description = "结算备注")
        private String settlementRemark;
    }
}