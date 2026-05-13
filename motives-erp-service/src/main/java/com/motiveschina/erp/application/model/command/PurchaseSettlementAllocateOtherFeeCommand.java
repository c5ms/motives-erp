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
@Schema(description = "采购结算费用分摊命令")
public class PurchaseSettlementAllocateOtherFeeCommand {

    @NotNull(message = "结算单ID不能为空")
    @Schema(description = "结算单ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long settlementId;

    @NotNull(message = "费用登记ID不能为空")
    @Schema(description = "费用登记ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long otherFeeId;

    @Valid
    @NotEmpty(message = "分摊条目列表不能为空")
    @Schema(description = "分摊条目列表")
    private List<Item> items = new ArrayList<>();

    @Data
    @Schema(description = "分摊条目")
    public static class Item {

        @NotNull(message = "物料批次ID不能为空")
        @Schema(description = "物料批次ID", requiredMode = Schema.RequiredMode.REQUIRED)
        private Long materialBatchId;

        @NotNull(message = "分摊金额不能为空")
        @Schema(description = "分摊金额", requiredMode = Schema.RequiredMode.REQUIRED)
        private BigDecimal amount;

        @Schema(description = "备注")
        private String remark;
    }
}