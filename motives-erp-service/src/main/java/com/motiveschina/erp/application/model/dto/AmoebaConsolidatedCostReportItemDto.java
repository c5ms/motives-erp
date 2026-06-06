package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "阿米巴合并成本报表明细项")
public class AmoebaConsolidatedCostReportItemDto {

    @Schema(description = "出货单ID")
    private Long id;

    @Schema(description = "出货单ID")
    private Long shipmentId;

    @Schema(description = "成本单ID")
    private Long shipmentCostId;

    @Schema(description = "成本单ID")
    private Long costId;

    @Schema(description = "成本单号")
    private String costNo;

    @Schema(description = "预算单ID")
    private Long budgetId;

    @Schema(description = "预算单号")
    private String budgetNo;

    @Schema(description = "成本单创建人ID")
    private Long costCreateBy;

    @Schema(description = "成本单创建人姓名")
    private String costCreateByName;

    @Schema(description = "成本单创建人部门")
    private String costCreateByDeptName;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户简称")
    private String customerShortName;

    @Schema(description = "款式ID")
    private Long styleId;

    @Schema(description = "大货款号")
    private String bulkStyleNo;

    @Schema(description = "发票号")
    private String invoiceNo;

    @Schema(description = "订单PO")
    private String orderPo;

    @Schema(description = "走货日期")
    private LocalDate shipDate;

    @Schema(description = "加贸手册号")
    private String emlHead;

    @Schema(description = "工厂名称")
    private String factoryName;

    @Schema(description = "走货数量")
    private Integer shipQuantity;

    @Schema(description = "往来账户名称")
    private String settlementCompanyName;

    @Schema(description = "汇率（格式化字符串）")
    private String exchangeRates;

    @Schema(description = "$面料费（FABRIC_RAW）")
    private BigDecimal fabricFeeUsd;

    @Schema(description = "$辅料费（ACCESSORY_RAW）")
    private BigDecimal accessoryFeeUsd;

    @Schema(description = "$加工费（PROCESSING_RAW）")
    private BigDecimal processingFeeUsd;

    @Schema(description = "$运输费（FREIGHT+PORT_FEE）")
    private BigDecimal transportFeeUsd;

    @Schema(description = "$税金（TAX）")
    private BigDecimal taxFeeUsd;

    @Schema(description = "$佣金（COMMISSION1+COMMISSION2）")
    private BigDecimal commissionFeeUsd;

    @Schema(description = "$其他费用（OTHER）")
    private BigDecimal otherFeeUsd;

    @Schema(description = "$成本合计")
    private BigDecimal totalCostUsd;

    @Schema(description = "$收汇金额")
    private BigDecimal foreignExchangeUsd;

    @Schema(description = "$利润")
    private BigDecimal profitUsd;

    @Schema(description = "利润率%")
    private BigDecimal profitRate;
}