package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.bulk.cost.FeeTypeCate;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "物料成本出运费用分摊明细")
public class BulkMaterialCostFreightDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "物料成本明细ID")
    private Long materialCostId;

    @Schema(description = "物料出运单ID")
    private Long materialPurchaseShipmentId;

    @Schema(description = "物料出运单编号")
    private String materialPurchaseShipmentNo;

    @Schema(description = "订舱费用项ID")
    private Long deliveryBookingFeeId;

    @Schema(description = "费用类型")
    private String feeType;

    @Schema(description = "费用类型类别（运费/启运港费用/目的港费用）")
    private FeeTypeCate feeTypeCate;

    @Schema(description = "原币币种")
    private String currency;

    @Schema(description = "原币分摊金额")
    private BigDecimal allocatedAmountOriginal;

    @Schema(description = "美元分摊金额")
    private BigDecimal allocatedAmountUsd;

    @Schema(description = "付款方ID（往来账户）")
    private Long payerId;

    @Schema(description = "付款方名称（往来账户）")
    private String payerName;

    @Schema(description = "订舱单号")
    private String deliveryBookingNo;

    @Schema(description = "收料单号")
    private String receiptNo;
}