package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.shipment.exp.BulkShipmentStatus;
import com.motiveschina.erp.domain.core.model.TransportType;
import com.motiveschina.erp.domain.core.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "出货单")
public class BulkShipmentDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "出货单号")
    private OrderNo no;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "款式ID")
    private Long styleId;

    @Schema(description = "款式", accessMode = Schema.AccessMode.READ_ONLY)
    private StyleVo style;

    @Schema(description = "订单ID")
    private Long bulkOrderId;

    @Schema(description = "订单", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkOrderVo bulkOrder;

    @Schema(description = "出货工厂ID")
    private Long outboundFactoryId;

    @Schema(description = "出货工厂", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo outboundFactory;

    @Schema(description = "结单工厂ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long takingFactoryId;

    @Schema(description = "结单工厂", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo takingFactory;

    @Schema(description = "手册工厂ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long emlFactoryId;

    @Schema(description = "手册工厂（来自排产关联加贸手册的加工厂）", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo emlFactory;

    @Schema(description = "发票号")
    private String invoiceNo;

    @Schema(description = "成衣出场日")
    private LocalDate exitDate;

    @Schema(description = "实际走货船期")
    private LocalDate shipDate;

    @Schema(description = "付款方式")
    private String paymentMethod;

    @Schema(description = "运输类型")
    private TransportType transportType;

    @Schema(description = "价格条款")
    private String incoterms;

    @Schema(description = "品牌")
    private String brand;

    @Schema(description = "境内货源地")
    private String inlandOrigin;

    @Schema(description = "往来账户（公司抬头/卖方）", accessMode = Schema.AccessMode.READ_ONLY)
    private CompanyVo company;

    @Schema(description = "生产排产ID")
    private Long productionScheduleId;

    @Schema(description = "出口单ID")
    private Long exportOrderId;

    @Schema(description = "出口单", accessMode = Schema.AccessMode.READ_ONLY)
    private ExportOrderVo exportOrder;

    @Schema(description = "订舱 ID")
    private Long shipmentOrderId;

    @Schema(description = "订舱", accessMode = Schema.AccessMode.READ_ONLY)
    private ShipmentOrderVo shipmentOrder;

    @Schema(description = "货运单 ID")
    private Long deliveryOrderId;

    @Schema(description = "排产信息", accessMode = Schema.AccessMode.READ_ONLY)
    private ProductionScheduleVo productionSchedule;

    @Schema(description = "走货数量")
    private Integer shipQuantity;

    @Schema(description = "实际到仓数量")
    private Integer stockedQuantity;

    @Schema(description = "单件毛重")
    private BigDecimal grossWeight;

    @Schema(description = "单件净重")
    private BigDecimal netWeight;

    @Schema(description = "总毛重（只读，tidy 计算）", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalGrossWeight;

    @Schema(description = "总净重（只读，tidy 计算）", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalNetWeight;

    @Schema(description = "总体积")
    private BigDecimal totalVolume;

    @Schema(description = "挂法")
    private String hangingMethod;

    @Schema(description = "纸箱箱型")
    private String cartonType;

    @Schema(description = "纸箱数量")
    private Integer cartonQuantity;

    @Schema(description = "订单单价（来自大货订单）", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal unitPrice;

    @Schema(description = "总价（只读，tidy 计算）", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalAmount;

    @Schema(description = "收汇金额（出口单价×数量）", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal forexExchangeAmount;

    @Schema(description = "包装方式")
    private String packing;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "运输状态", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkShipmentStatus status;

    @Schema(description = "是否已走货（订舱完成）")
    private Boolean isShipped;

    @Schema(description = "走货完成（该产线最后一次走货）")
    private Boolean isFinal;

    @Schema(description = "报关委托编号（仅 listBulkShipments 等场景填充）", accessMode = Schema.AccessMode.READ_ONLY)
    private String cusExpRequestNo;

    @Schema(description = "加贸手册 ID")
    private Long emlHeadId;

    @Schema(description = "加贸手册信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SasNptsEmlHeadVo emlHead;

    @Schema(description = "手册项号")
    private Integer emlItemNo;

    @Schema(description = "项号（报关/发票等排序合并用）")
    private Integer itemNo;

    @Schema(description = "是否已做成本")
    private Boolean isCost;

    @Schema(description = "成本单", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkCostVo bulkCost;

    @Schema(description = "物料成本（美元）")
    private BigDecimal materialCostUsd;

    @Schema(description = "加工成本（原币）")
    private BigDecimal processingCost;

    @Schema(description = "加工成本（美元）")
    private BigDecimal processingCostUsd;

    @Schema(description = "去税加工成本（原币）= processingCost ÷ (1 + taxRate/100)，仅人民币+有税率")
    private BigDecimal processingCostWithoutTax;

    @Schema(description = "加工合同税率（从合同继承）")
    private BigDecimal processingTaxRate;

    @Schema(description = "运输成本")
    private BigDecimal shippingCost;

    @Schema(description = "出运成本（美元）= 出运费用明细汇总")
    private BigDecimal shippingCostUsd;

    @Schema(description = "佣金成本1分摊（美元）")
    private BigDecimal commissionCost1Usd;

    @Schema(description = "佣金成本2分摊（美元）")
    private BigDecimal commissionCost2Usd;

    @Schema(description = "税金分摊（美元）")
    private BigDecimal allocatedTaxCostUsd;

    @Schema(description = "其他杂费分摊（美元）")
    private BigDecimal allocatedOtherCostUsd;

    @Schema(description = "总成本（美元）")
    private BigDecimal totalCostUsd;

    @Schema(description = "FOB金额(USD) = 物料成本 + 加工成本 + 人民币出运费用")
    private BigDecimal fobAmountUsd;

    @Schema(description = "报关单价(USD) = 成本单价 / 成本率")
    private BigDecimal customsUnitPrice;

    @Schema(description = "出口单价")
    private BigDecimal shippingUnitPrice;

    @Schema(description = "关税税率(%)，用户输入")
    private BigDecimal tariffRate;

    @Schema(description = "关税金额(USD) = 报关单价 × 税率 × 数量（成本核算统一用美元）")
    private BigDecimal tariffAmount;

    @Schema(description = "物料出运运输成本分摊(USD)")
    private BigDecimal allocatedMaterialShipmentCostUsd;

    @Schema(description = "成本单价（美元）")
    private BigDecimal costUnitPrice;

    @Schema(description = "清关单价（美元）= 成本单价")
    private BigDecimal clearanceUnitPrice;

    @Schema(description = "成本率")
    private BigDecimal costRate;

    @Schema(description = "货币")
    private String currency;

    @Schema(description = "结算单ID")
    private Long settlementId;

    @Schema(description = "结算数量")
    private Integer settledQty;

    @Schema(description = "结算单价")
    private BigDecimal settledUnitPrice;

    @Schema(description = "结算金额")
    private BigDecimal settledAmount;

    @Schema(description = "扣补款总额")
    private BigDecimal totalFeeAmount;

    @Schema(description = "用于成本的扣补款金额")
    private BigDecimal feeAmountForCost;

    @Schema(description = "费用分摊金额")
    private BigDecimal allocatedFeeAmount;

    @Schema(description = "发票单价")
    private BigDecimal invoiceUnitPrice;

    @Schema(description = "结算备注/差异原因")
    private String settlementRemark;

    @Schema(description = "往来账户（从加工合同继承）", accessMode = Schema.AccessMode.READ_ONLY)
    private CompanyVo settlementCompany;

    @Schema(description = "收款工厂（从加工合同继承）", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo paymentFactory;

    @Schema(description = "扣补款列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<ProductionSettlementFeeDto> fees;

    @Schema(description = "费用分摊明细列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<ProductionSettlementFeeAllocationDto> allocations;

    @Schema(description = "出货明细")
    private List<BulkShipmentItemDto> items;

    @Schema(description = "物料成本（成本单视角）", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal materialCostForCostView;

    @Schema(description = "物料成本明细（成本单视角）", accessMode = Schema.AccessMode.READ_ONLY)
    private List<BulkMaterialCostDto> materialCosts;

    @Schema(description = "报价GP（来自报价单）", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal quotedGp;

    @Schema(description = "预算GP（来自预算明细）", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal budgetGp;

    @Schema(description = "关税结算单ID")
    private Long tariffSettlementId;

    @Schema(description = "关税结算金额")
    private BigDecimal tariffSettlementAmount;

    @Schema(description = "是否已关税结算")
    private Boolean isTariffSettled;

    @Schema(description = "关税结算扣补款金额合计")
    private BigDecimal tariffFeeAmount;

    @Schema(description = "关税结算扣补款明细列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<TariffSettlementFeeDto> tariffFees;
}
