package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.core.model.FeeType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "运输成本分摊明细")
public class LogisticsFeeAllocationDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "订舱单ID")
    private Long logisticsAcceptanceId;

    @Schema(description = "费用项ID")
    private Long logisticsFeeId;

    @Schema(description = "费用类型")
    private FeeType feeType;

    @Schema(description = "出货单ID")
    private Long bulkShipmentId;

    @Schema(description = "物料出运ID")
    private Long materialShipmentId;

    @Schema(description = "发票号")
    private String invoiceNo;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "原币分摊金额")
    private BigDecimal allocatedAmount;

    @Schema(description = "货代公司名称")
    private String forwarderName;

    @Schema(description = "付款方名称（往来账户）")
    private String payerName;
}
