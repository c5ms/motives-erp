package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.core.model.FeeType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Schema(description = "成本单出运费用明细")
public class BulkShipmentCostDetailDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "出货单ID")
    private Long bulkShipmentId;

    @Schema(description = "大货订单号")
    private String bulkOrderNo;

    @Schema(description = "发票号")
    private String invoiceNo;

    @Schema(description = "出货日期")
    private LocalDate shipDate;

    @Schema(description = "出货数量")
    private Integer shipQuantity;

    @Schema(description = "物流受理ID")
    private Long acceptanceId;

    @Schema(description = "物流受理编号")
    private String acceptanceNo;

    @Schema(description = "费用项ID")
    private Long logisticsFeeId;

    @Schema(description = "费用类型")
    private FeeType feeType;

    @Schema(description = "货代公司")
    private String forwarderName;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "原币分摊金额")
    private BigDecimal shippingCostOriginal;

    @Schema(description = "汇率")
    private BigDecimal rate;

    @Schema(description = "美元分摊金额")
    private BigDecimal shippingCostUsd;

    @Schema(description = "付款方ID")
    private Long payerId;

    @Schema(description = "付款方名称（往来账户）")
    private String payerName;
}
