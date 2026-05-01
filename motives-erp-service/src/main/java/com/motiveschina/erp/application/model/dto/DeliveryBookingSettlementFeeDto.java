package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.core.model.FeeType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "船务费结算明细")
public class DeliveryBookingSettlementFeeDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "结算单ID")
    private Long settlementId;

    @Schema(description = "出运订舱费用ID")
    private Long deliveryBookingFeeId;

    @Schema(description = "费用类型")
    private FeeType feeType;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "预计金额")
    private BigDecimal expectedAmount;

    @Schema(description = "实际金额")
    private BigDecimal actualAmount;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "是否自定义费用")
    private Boolean isCustom;

    @Schema(description = "订舱费用是否已结算（出运订舱费用表 is_settled，仅订舱来源行有值）")
    private Boolean bookingFeeSettled;

    @Schema(description = "所属结算单是否已付款")
    private Boolean settlementPaid;
}
