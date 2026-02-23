package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "预算单明细")
public class BulkBudgetItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "预算单ID")
    private Long budgetId;

    @Schema(description = "订单ID")
    private Long bulkOrderId;

    @Schema(description = "订单信息")
    private BulkOrderVo bulkOrder;

    @Schema(description = "单件加工费")
    private BigDecimal processingFee;

    @Schema(description = "单件运输费")
    private BigDecimal shippingFee;

    @Schema(description = "单件管理费")
    private BigDecimal managementFee;

    @Schema(description = "单件其他费")
    private BigDecimal otherFee;

    @Schema(description = "单件总成本")
    private BigDecimal totalCost;

    @Schema(description = "预算单价")
    private BigDecimal unitPrice;

    @Schema(description = "gp")
    private BigDecimal gp;

    @Schema(description = "面料费")
    private BigDecimal fabricFee;

    @Schema(description = "辅料费")
    private BigDecimal accessoryFee;

    @Schema(description = "FOB成本（面料+辅料+加工）")
    private BigDecimal fobCost;

    @Schema(description = "佣金")
    private BigDecimal commission;

    @Schema(description = "税金")
    private BigDecimal tax;

    @Schema(description = "单件利润")
    private BigDecimal unitProfit;
}
