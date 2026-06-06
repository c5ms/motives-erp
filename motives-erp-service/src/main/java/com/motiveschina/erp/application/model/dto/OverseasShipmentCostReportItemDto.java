package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.motiveschina.erp.domain.core.model.CostType;
import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.core.model.Region;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "国外走货成本报表明细项")
public class OverseasShipmentCostReportItemDto {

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

    @Schema(description = "各公司成本明细")
    private List<CompanyCostDetail> companyCostDetails;

    @Schema(description = "$税金")
    private BigDecimal taxCostUsd;

    @Schema(description = "$佣金1")
    private BigDecimal commissionCost1Usd;

    @Schema(description = "$佣金2")
    private BigDecimal commissionCost2Usd;

    @Schema(description = "$其他杂费")
    private BigDecimal otherCostUsd;

    @Schema(description = "$成本合计")
    private BigDecimal totalCostUsd;

    @Schema(description = "$收汇金额")
    private BigDecimal foreignExchangeUsd;

    @Schema(description = "$利润")
    private BigDecimal profitUsd;

    @Schema(description = "利润率%")
    private BigDecimal profitRate;

    @Data
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "公司成本明细")
    public static class CompanyCostDetail {

        @Schema(description = "往来账户ID")
        private Long companyId;

        @Schema(description = "公司简称")
        private String companyShortName;

        @Schema(description = "公司区域")
        private Region companyRegion;

        @Schema(description = "$面料原始成本")
        private BigDecimal fabricRawUsd;

        @Schema(description = "$面料加价成本（仅国内公司）")
        private BigDecimal fabricMarkupUsd;

        @Schema(description = "$辅料原始成本")
        private BigDecimal accessoryRawUsd;

        @Schema(description = "$辅料加价成本（仅国内公司）")
        private BigDecimal accessoryMarkupUsd;

        @Schema(description = "$加工费原始成本")
        private BigDecimal processingRawUsd;

        @Schema(description = "$加工费加价成本（仅国内公司）")
        private BigDecimal processingMarkupUsd;

        @Schema(description = "$成衣启运港杂")
        private BigDecimal bulkOriginPortFeeUsd;

        @Schema(description = "$成衣目的港杂")
        private BigDecimal bulkDestPortFeeUsd;

        @Schema(description = "$成衣运费")
        private BigDecimal bulkFreightUsd;

        @Schema(description = "$物料船务费")
        private BigDecimal materialLogisticsUsd;
    }

    @Data
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "公司船务费明细")
    public static class CompanyShippingCost {

        @Schema(description = "往来账户ID")
        private Long companyId;

        @Schema(description = "费用类型分类")
        private CostType feeTypeCate;

        @Schema(description = "货物类型")
        private GoodType goodType;

        @Schema(description = "金额(USD)")
        private BigDecimal amountUsd;
    }
}