package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "采购结算明细")
public class PurchaseSettlementItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "结算ID")
    private Long settlementId;

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "采购明细ID")
    private Long purchaseItemId;

    @Schema(description = "已结算数量")
    private BigDecimal settledQuantity;

    @Schema(description = "订单数量")
    private BigDecimal quantity;

    @Schema(description = "订单单价")
    private BigDecimal price;

    @Schema(description = "已收货数量")
    private BigDecimal receivedQty;

    @Schema(description = "已退货数量")
    private BigDecimal returnedQty;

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

    @Schema(description = "物料信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialVo material;
}

