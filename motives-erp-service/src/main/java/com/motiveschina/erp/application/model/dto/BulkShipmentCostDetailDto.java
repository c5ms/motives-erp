package com.motiveschina.erp.application.model.dto;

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

    @Schema(description = "订舱ID")
    private Long bookingId;

    @Schema(description = "订舱编号")
    private String bookingNo;

    @Schema(description = "费用项ID")
    private Long deliveryBookingFeeId;

    @Schema(description = "费用类型")
    private String feeType;

    @Schema(description = "费用类型类别")
    private String feeTypeCate;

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