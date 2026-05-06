package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.motiveschina.erp.domain.core.model.CostType;
import com.motiveschina.erp.domain.core.model.DeliveryGoodType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "财务成本报表明细项")
public class FinancialCostReportItemDto {

    @Schema(description = "出货单ID")
    private Long id;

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

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "出货单ID")
    private Long shipmentId;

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

    @Schema(description = "$物料成本")
    private BigDecimal materialCostUsd;

    @Schema(description = "$加工费")
    private BigDecimal processingCostUsd;

    @Schema(description = "$运输成本")
    private BigDecimal shippingCostUsd;

    @Schema(description = "$总成本")
    private BigDecimal totalCostUsd;

    @Schema(description = "$面料成本（国内公司美元）")
    private BigDecimal fabricCostUsd;

    @Schema(description = "$辅料成本（国内公司美元）")
    private BigDecimal accessoryCostUsd;

    @Schema(description = "$国内成本合计")
    private BigDecimal domesticCostUsd;

    @Schema(description = "￥面料成本（国内公司）")
    private BigDecimal fabricCostRmb;

    @Schema(description = "￥辅料成本（国内公司）")
    private BigDecimal accessoryCostRmb;

    @Schema(description = "￥去税加工费（国内公司）")
    private BigDecimal processingCostRmbWithoutTax;

    @Schema(description = "￥含税加工费（国内公司）")
    private BigDecimal processingCostRmbWithTax;

    @Schema(description = "￥港杂费（启运港+目的港）")
    private BigDecimal portFeeRmb;

    @Schema(description = "￥运输费")
    private BigDecimal transportFeeRmb;

    @Schema(description = "￥国内成本合计")
    private BigDecimal domesticCostRmb;

    @Schema(description = "$佣金成本1")
    private BigDecimal commissionCost1Usd;

    @Schema(description = "$佣金成本2")
    private BigDecimal commissionCost2Usd;

    @Schema(description = "$税金分摊")
    private BigDecimal taxCostUsd;

    @Schema(description = "$其他杂费分摊")
    private BigDecimal otherCostUsd;

    @Schema(description = "$收汇金额")
    private BigDecimal foreignExchangeAmountUsd;

    @Schema(description = "$利润")
    private BigDecimal profitUsd;

    @Schema(description = "利润率%")
    private BigDecimal profitRate;

    @Schema(description = "汇率列表")
    private List<CurrencyExchangeRateDto> exchangeRates;

    @Schema(description = "成本账明细")
    private List<ShipmentCostLedgerDto> costLedgers;

    @Schema(description = "各公司船务费明细")
    private List<CompanyShippingCost> companyShippingCosts;

    @Data
    @Schema(description = "各公司船务费")
    public static class CompanyShippingCost {

        @Schema(description = "往来账户ID")
        private Long companyId;

        @Schema(description = "费用类型分类（FREIGHT=运费/ORIGIN_PORT_FEE=启运港费用/DEST_PORT_FEE=目的港费用）")
        private CostType feeTypeCate;

        @Schema(description = "货物类型（BULK=成衣/MATERIAL=物料）")
        private DeliveryGoodType goodType;

        @Schema(description = "金额(USD)")
        private BigDecimal amountUsd;
    }
}