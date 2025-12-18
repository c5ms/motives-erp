package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(description = "保存结算单明细指令")
public class SettlementOrderItemsCommand {

    @NotNull(message = "结算ID不能为空")
    @Schema(description = "结算ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long settlementId;

    @NotNull(message = "结算单ID不能为空")
    @Schema(description = "结算单ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long settlementOrderId;

    @NotNull(message = "明细列表不能为空")
    @Schema(description = "明细列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<SettlementOrderItemCommand> items;

    @Data
    @Schema(description = "结算单明细项")
    public static class SettlementOrderItemCommand {
        @Schema(description = "明细ID，更新时使用")
        private Long id;

        @NotNull(message = "采购明细ID不能为空")
        @Schema(description = "采购明细ID", requiredMode = Schema.RequiredMode.REQUIRED)
        private Long purchaseOrderItemId;

        @Schema(description = "销售订单ID")
        private Long salesOrderId;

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

