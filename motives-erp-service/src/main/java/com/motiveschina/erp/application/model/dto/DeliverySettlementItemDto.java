package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "出运结算明细")
public class DeliverySettlementItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "结算ID")
    private Long settlementId;

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "出运明细ID")
    private Long deliveryItemId;

    @Schema(description = "已结算数量")
    private BigDecimal settledQuantity;

    @Schema(description = "已结算金额")
    private BigDecimal settledAmount;

    @Schema(description = "出运数量")
    private BigDecimal quantity;

    @Schema(description = "单价")
    private BigDecimal price;

    @Schema(description = "大货订单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkOrderVo bulkOrder;

    @Schema(description = "结算单明细ID")
    private Long settlementOrderItemId;

    @Schema(description = "结算单价")
    private BigDecimal adjustedPrice;

    @Schema(description = "结算数量")
    private BigDecimal adjustedQuantity;

    @Schema(description = "结算单明细备注")
    private String adjustedRemark;

    @Schema(description = "费用类型")
    private String feeType;

    @Schema(description = "预计金额")
    private BigDecimal expectedAmount;

    @Schema(description = "费用备注")
    private String feeRemark;
}
