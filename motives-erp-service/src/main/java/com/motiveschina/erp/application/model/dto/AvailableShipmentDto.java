package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Schema(description = "可对开走货数据")
public class AvailableShipmentDto {

    @Schema(description = "走货单ID")
    private Long id;

    @Schema(description = "走货单号")
    private String no;

    @Schema(description = "发票号")
    private String invoiceNo;

    @Schema(description = "出货日期")
    private LocalDate shipDate;

    @Schema(description = "客户")
    private CustomerVo customer;

    @Schema(description = "款式")
    private StyleVo style;

    @Schema(description = "大货订单")
    private BulkOrderVo bulkOrder;

    @Schema(description = "出货工厂")
    private FactoryVo outboundFactory;

    @Schema(description = "接单工厂")
    private FactoryVo takingFactory;

    @Schema(description = "走货数量")
    private Integer shipQuantity;

    @Schema(description = "出口单价")
    private BigDecimal shippingUnitPrice;

    @Schema(description = "总价")
    private BigDecimal totalAmount;

    @Schema(description = "加工费结算金额")
    private BigDecimal settledAmount;

    @Schema(description = "加工费扣补款")
    private BigDecimal totalFeeAmount;

    @Schema(description = "物料成本（美元）")
    private BigDecimal materialCostUsd;

    @Schema(description = "物料成本（人民币）")
    private BigDecimal materialCostCny;

    @Schema(description = "物料对开状态")
    private String materialCounterpartStatus;

    @Schema(description = "成衣发票状态")
    private String garmentInvoiceStatus;

    @Schema(description = "是否已结算")
    private Boolean isSettled;

    @Schema(description = "是否已做成本")
    private Boolean isCost;
}