package com.motiveschina.erp.application.model.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "可对开走货数据查询条件")
public class AvailableShipmentQuery {

    @Schema(description = "往来账户ID")
    private Long companyId;

    @Schema(description = "出货工厂ID")
    private Long outboundFactoryId;

    @Schema(description = "走货单号")
    private String no;

    @Schema(description = "发票号")
    private String invoiceNo;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "款式ID")
    private Long styleId;

    @Schema(description = "出货日期开始")
    private LocalDate shipDateStart;

    @Schema(description = "出货日期结束")
    private LocalDate shipDateEnd;

    @Schema(description = "是否已结算")
    private Boolean isSettled;

    @Schema(description = "是否已做成本")
    private Boolean isCost;

    @Schema(description = "物料对开状态")
    private String materialCounterpartStatus;

    @Schema(description = "成衣发票状态")
    private String garmentInvoiceStatus;
}