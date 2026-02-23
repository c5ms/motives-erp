package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(description = "更新结算单明细命令")
public class SettlementRequestOrderUpdateItemsCommand {

    @NotNull(message = "结算ID不能为空")
    @Schema(description = "结算ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long settlementId;

    @NotNull(message = "结算单ID不能为空")
    @Schema(description = "结算单ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long settlementOrderId;

    @NotNull(message = "明细列表不能为空")
    @Schema(description = "明细列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<SettlementRequestOrderItemCommand> items;

    @Data
    @Schema(description = "结算单明细项")
    public static class SettlementRequestOrderItemCommand {
        @Schema(description = "明细ID，更新时使用")
        private Long id;

        @Schema(description = "采购明细ID")
        private Long purchaseItemId;

        @Schema(description = "生产明细ID")
        private Long productionItemId;

        @Schema(description = "出运明细ID")
        private Long deliveryItemId;

        @Schema(description = "大货订单ID")
        private Long bulkOrderId;

        @NotNull(message = "结算单价不能为空")
        @Schema(description = "结算单价", requiredMode = Schema.RequiredMode.REQUIRED)
        private BigDecimal price;

        @NotNull(message = "结算数量不能为空")
        @Schema(description = "结算数量", requiredMode = Schema.RequiredMode.REQUIRED)
        private BigDecimal quantity;

        @Schema(description = "备注")
        private String remark;
    }
}
