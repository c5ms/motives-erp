package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 拆分排产命令
 * 将原排产拆分到新工厂
 */
@Data
@Schema(description = "拆分排产命令")
public class SplitScheduleCommand {

    @NotNull(message = "目标工厂ID必填")
    @Schema(description = "目标工厂ID")
    private Long factoryId;

    @NotNull(message = "工厂交期必填")
    @Schema(description = "工厂交期")
    private LocalDate deliveryDate;

    @Schema(description = "加工费币种")
    private String currency;

    @Schema(description = "加工费单价")
    private BigDecimal unitPrice;

    @NotEmpty(message = "拆分明细必填且不能为空")
    @Schema(description = "拆分明细")
    private List<SplitItem> items;

    @Data
    @Schema(description = "拆分明细项")
    public static class SplitItem {

        @NotNull(message = "订单明细ID必填")
        @Schema(description = "订单明细ID")
        private Long bulkOrderItemId;

        @NotNull(message = "拆分数量必填")
        @Schema(description = "拆分数量")
        private Integer splitQty;
    }

    public int getTotalSplitQty() {
        if (items == null || items.isEmpty()) {
            return 0;
        }
        return items.stream()
            .mapToInt(item -> item.getSplitQty() != null ? item.getSplitQty() : 0)
            .sum();
    }
}