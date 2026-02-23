package com.motiveschina.erp.application.model.command;

import com.motiveschina.erp.domain.financial.SettlementRequestOrderFeeDetailType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(description = "更新结算单扣补款明细命令")
public class SettlementRequestOrderUpdateFeeDetailsCommand {

    @NotNull(message = "结算ID不能为空")
    @Schema(description = "结算ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long settlementId;

    @NotNull(message = "结算单ID不能为空")
    @Schema(description = "结算单ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long settlementOrderId;

    @NotNull(message = "明细列表不能为空")
    @Schema(description = "明细列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<SettlementRequestOrderFeeDetailCommand> items;

    @Data
    @Schema(description = "结算单扣补款明细项")
    public static class SettlementRequestOrderFeeDetailCommand {
        @Schema(description = "明细ID，更新时使用")
        private Long id;

        @NotNull(message = "结算单物料项ID不能为空")
        @Schema(description = "结算单物料项ID", requiredMode = Schema.RequiredMode.REQUIRED)
        private Long settlementOrderItemId;

        @NotNull(message = "大货订单ID不能为空")
        @Schema(description = "大货订单ID", requiredMode = Schema.RequiredMode.REQUIRED)
        private Long bulkOrderId;

        @NotNull(message = "名称不能为空")
        @Schema(description = "名称", requiredMode = Schema.RequiredMode.REQUIRED)
        private String name;

        @NotNull(message = "扣补款类型不能为空")
        @Schema(description = "扣补款类型", requiredMode = Schema.RequiredMode.REQUIRED)
        private SettlementRequestOrderFeeDetailType type;

        @NotNull(message = "费用不能为空")
        @Schema(description = "费用", requiredMode = Schema.RequiredMode.REQUIRED)
        private BigDecimal fee;

        @Schema(description = "备注")
        private String remark;
    }
}
