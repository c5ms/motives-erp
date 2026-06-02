package com.motiveschina.erp.domain.shipment.exp;

import com.motiveschina.erp.domain.bulk.cost.BulkCost;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.Money;
import com.motiveschina.erp.domain.core.model.TransportType;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.shipment.singwindow.SasNptsEmlHead;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.domain.sys.style.Style;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import com.motiveschina.erp.framework.utils.AmountUtil;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Table(name = "bulk_shipment")
@Entity
@Getter
@Setter
@FieldNameConstants
public class BulkShipment extends AbstractDomainRoot {

    // ====== 基本信息 ======

    // 出货单号
    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", length = 50)
    private OrderNo no;

    // 客户
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    // 款式
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "style_id")
    private Style style;

    // 大货订单
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_order_id")
    private BulkOrder bulkOrder;

    // 大货排产
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "production_schedule_id")
    private ProductionSchedule productionSchedule;

    // 出货工厂
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "outbound_factory_id")
    private Factory outboundFactory;

    // 接单工厂
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "taking_factory_id")
    private Factory takingFactory;

    // 手册工厂
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "eml_factory_id")
    private Factory emlFactory;

    // ====== 出运信息 ======

    // 发票号
    @Column(name = "invoice_no", length = 50)
    private String invoiceNo;

    // 成衣出场日
    @Column(name = "exit_date")
    private LocalDate exitDate;

    // 走货日期
    @Column(name = "ship_date")
    private LocalDate shipDate;

    // 付款方式
    @Column(name = "payment_method", length = 20)
    private String paymentMethod;

    // 运输类型
    @Enumerated(EnumType.STRING)
    @Column(name = "transport_type", length = 30)
    private TransportType transportType;

    // 价格条款（FOB、CIF 等）
    @Column(name = "incoterms", length = 50)
    private String incoterms;

    // 加贸手册
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "eml_head_id")
    private SasNptsEmlHead emlHead;

    // 手册项号（加贸手册对应项号）
    @Column(name = "eml_item_no")
    private Integer emlItemNo;

    // ====== 出口单/订舱/报关关联 ======

    // 出口单ID
    @Column(name = "export_order_id")
    private Long exportOrderId;

    // 物流受理ID
    @Column(name = "logistics_acceptance_id")
    private Long logisticsAcceptanceId;

    // 订舱单ID
    @Column(name = "shipment_order_id")
    private Long shipmentOrderId;

    // ====== 数量与重量 ======

    // 走货数量
    @Column(name = "ship_quantity")
    private Integer shipQuantity = 0;

    // 到仓数量
    @Column(name = "stocked_quantity")
    private Integer stockedQuantity = 0;

    // 单件毛重
    @Column(name = "gross_weight", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal grossWeight;

    // 单件净重
    @Column(name = "net_weight", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal netWeight;

    // 总毛重（单件毛重×数量）
    @Column(name = "total_gross_weight", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalGrossWeight;

    // 总净重（单件净重×数量）
    @Column(name = "total_net_weight", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalNetWeight;

    // 总体积
    @Column(name = "total_volume", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalVolume;

    // ====== 包装信息 ======

    // 挂法
    @Column(name = "hanging_method", length = 100)
    private String hangingMethod;

    // 纸箱箱型
    @Column(name = "carton_type", length = 100)
    private String cartonType;

    // 纸箱数量
    @Column(name = "carton_quantity")
    private Integer cartonQuantity;

    // 包装方式
    @Column(name = "packing_packing", length = 100)
    private String packing;

    // ====== 报关信息 ======

    // 品牌
    @Column(name = "brand", length = 100)
    private String brand;

    // 境内货源地
    @Column(name = "inland_origin", length = 100)
    private String inlandOrigin;

    // 报关项号（订舱时用户标记，用于报关单对应项号）
    @Column(name = "item_no")
    private Integer itemNo;

    // 备注
    @Column(name = "remark", length = 1000)
    private String remark;

    // ====== 金额信息 ======

    // 公式：总价 = 报关单价 × 出运数量
    @Column(name = "total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount;

    // 货币
    @Column(name = "currency", length = 20)
    private String currency;

    // ====== 状态与标识 ======

    // 业务状态：DRAFT=草稿，EFFECTIVE=已走货
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 50)
    private BulkShipmentStatus status = BulkShipmentStatus.DRAFT;

    // 是否最后走货（该产线最后一次走货）
    @Column(name = "is_final", columnDefinition = "boolean default false")
    private Boolean isFinal = false;

    // 是否已做成本
    @Column(name = "is_cost", columnDefinition = "boolean default false")
    private Boolean isCost = false;

    // 是否已走货（订舱完成）
    @Column(name = "is_shipped", columnDefinition = "boolean default false")
    private Boolean isShipped = false;

    // 是否已完成加工费结算
    @Column(name = "is_settled", columnDefinition = "boolean default false")
    private Boolean isSettled = false;

    // 状态机控制 成本账入账后标记为true 防止重复入账
    @Column(name = "is_cost_ledgered")
    private Boolean isCostLedgered = false;

    // 状态机控制 利润账入账后标记为true 防止重复入账
    @Column(name = "is_profit_ledgered")
    private Boolean isProfitLedgered = false;

    // ====== 入账状态方法 ======
    // 成本单
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_shipment_cost_id")
    private BulkCost bulkCost;
    // 物料成本（美元）
    @Column(name = "material_cost_usd", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal materialCostUsd = BigDecimal.ZERO;
    // 加工成本（原币）
    @Column(name = "processing_cost", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal processingCost = BigDecimal.ZERO;
    // 加工成本（美元）
    @Column(name = "processing_cost_usd", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal processingCostUsd = BigDecimal.ZERO;
    // 去税加工成本（原币）= processingCost ÷ (1 + taxRate/100)，仅人民币+有税率时计算
    @Column(name = "processing_cost_without_tax", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal processingCostWithoutTax;
    // 运输成本（原币）
    @Column(name = "shipping_cost", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal shippingCost = BigDecimal.ZERO;
    // 运输成本（美元）
    @Column(name = "shipping_cost_usd", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal shippingCostUsd = BigDecimal.ZERO;

    // ====== 成本相关 ======
    // 总成本（美元）
    @Column(name = "total_cost_usd", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalCostUsd = BigDecimal.ZERO;
    // 佣金成本1分摊（美元）
    @Column(name = "commission_cost1_usd", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal commissionCost1Usd = BigDecimal.ZERO;
    // 佣金成本2分摊（美元）
    @Column(name = "commission_cost2_usd", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal commissionCost2Usd = BigDecimal.ZERO;
    // 税金分摊（美元）
    @Column(name = "allocated_tax_cost_usd", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal allocatedTaxCostUsd = BigDecimal.ZERO;
    // 其他杂费分摊（美元）
    @Column(name = "allocated_other_cost_usd", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal allocatedOtherCostUsd = BigDecimal.ZERO;
    // FOB金额（美元）= 物料成本(USD) + 加工成本(USD) + 出运成本中的人民币费用(÷汇率)
    @Column(name = "fob_amount_usd", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal fobAmountUsd = BigDecimal.ZERO;
    // 报关单价（美元）= 成本单价 / 成本率（出运订舱提交时计算，成本单不再重新计算）
    @Column(name = "customs_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal customsUnitPrice;
    // 出口单价
    @Column(name = "shipping_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal shippingUnitPrice;
    // 总税率（%）= Σ各税种税率，用户输入
    @Column(name = "tariff_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal tariffRate = BigDecimal.ZERO;
    // 报关税金（美元）= 报关单价 × 总税率 × 出货数量（成本核算统一用美元）
    @Column(name = "tariff_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal tariffAmount = BigDecimal.ZERO;
    // 单件平均成本（美元）= Σ(materialCosts.consumeAmountUsd) / shipQuantity
    @Column(name = "cost_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal costUnitPrice;
    // 物料出口运输成本分摊（美元）
    @Column(name = "allocated_material_export_cost_usd", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal allocatedMaterialExportCostUsd = BigDecimal.ZERO;
    // 清关单价（美元）= 成本单价
    @Column(name = "clearance_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal clearanceUnitPrice;
    // 成本率（从 ProfitRate 获取）
    @Column(name = "cost_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal costRate;
    // 利润率配置ID（关联 ProfitRate）
    @Column(name = "profit_rate_id")
    private Long profitRateId;
    // 结算单ID
    @Column(name = "settlement_id")
    private Long settlementId;
    // 结算数量
    @Column(name = "settled_qty")
    private Integer settledQty;
    // 结算单价
    @Column(name = "settled_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal settledUnitPrice;
    // 结算金额
    @Column(name = "settled_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal settledAmount;
    // 扣补款总额
    @Column(name = "total_fee_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalFeeAmount = BigDecimal.ZERO;
    // 入成本的扣补款总额
    @Column(name = "fee_amount_for_cost", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal feeAmountForCost = BigDecimal.ZERO;
    @Column(name = "allocated_fee_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal allocatedFeeAmount = BigDecimal.ZERO;

    // ====== 加工费结算 ======
    // 发票单价
    @Column(name = "invoice_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal invoiceUnitPrice;
    // 结算备注
    @Column(name = "settlement_remark", length = 200)
    private String settlementRemark;
    // 往来账户（从加工合同继承）
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "settlement_company_id")
    private Company settlementCompany;
    // 收款工厂（从加工合同继承）
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_factory_id")
    private Factory paymentFactory;
    // 加工合同税率（从加工合同继承）
    @Column(name = "processing_tax_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal processingTaxRate;

    // ====== 关税结算 ======
    // 关税结算单ID
    @Column(name = "tariff_settlement_id")
    private Long tariffSettlementId;
    // 关税结算金额（用户填写的实际税金）
    @Column(name = "tariff_settlement_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal tariffSettlementAmount;
    // 是否已关税结算
    @Column(name = "is_tariff_settled", columnDefinition = "boolean default false")
    private Boolean isTariffSettled = false;
    // 关税结算扣补款金额合计
    @Column(name = "tariff_fee_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal tariffFeeAmount = BigDecimal.ZERO;

    // 出货明细
    @OneToMany(mappedBy = "bulkShipment", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BulkShipmentItem> items = new ArrayList<>();

    public boolean canCost() {
        return !Boolean.TRUE.equals(isCostLedgered);
    }

    public boolean canProfit() {
        return !Boolean.TRUE.equals(isProfitLedgered);
    }

    public void markCostLedgered() {
        this.isCostLedgered = true;
    }

    public void markProfitLedgered() {
        this.isProfitLedgered = true;
    }

    public void clearCostLedgered() {
        this.isCostLedgered = false;
    }

    // ====== 出货明细 ======

    public void clearProfitLedgered() {
        this.isProfitLedgered = false;
    }

    // ====== 业务方法 ======

    public void submit() {
        AssertionUtils.must(this.status == BulkShipmentStatus.DRAFT, "仅草稿可提交");
        AssertionUtils.must(StringUtils.isNotBlank(this.invoiceNo), "发票号不能为空");
        AssertionUtils.must(this.exitDate != null, "成衣出场日不能为空");
        AssertionUtils.must(this.shipDate != null, "出货日期不能为空");
        AssertionUtils.must(StringUtils.isNotBlank(this.paymentMethod), "付款方式不能为空");
        AssertionUtils.must(this.transportType != null, "运输类型不能为空");
        AssertionUtils.must(StringUtils.isNotBlank(this.incoterms), "价格条款不能为空");
        AssertionUtils.must(this.shippingUnitPrice != null, "出口单价不能为空");
        this.status = BulkShipmentStatus.EFFECTIVE;
    }

    public void revoke() {
        AssertionUtils.must(this.status == BulkShipmentStatus.EFFECTIVE, "仅已确认可撤销");
        AssertionUtils.must(this.exportOrderId == null, "已提交到出口单不可撤销，请先在出口单中移除");
        AssertionUtils.must(this.logisticsAcceptanceId == null, "已绑定订舱不可撤销，请先撤销订舱");
        AssertionUtils.must(!Boolean.TRUE.equals(this.isShipped), "已走货不可撤销，请先撤销订舱");
        this.exportOrderId = null;
        this.status = BulkShipmentStatus.DRAFT;
    }

    public void markShipped() {
        this.isShipped = true;
    }

    public void revokeShipment() {
        AssertionUtils.must(!Boolean.TRUE.equals(this.isCost), "已做成本单不可撤销走货");
        this.isShipped = false;
    }

    public void tidy() {
        this.shipQuantity = this.items.stream()
            .mapToInt(item -> item.getShipQuantity() != null ? item.getShipQuantity() : 0)
            .sum();

        if (shipQuantity > 0) {
            var qty = BigDecimal.valueOf(shipQuantity);
            if (grossWeight != null) {
                totalGrossWeight = AmountUtil.roundWeightVolume(grossWeight.multiply(qty));
            }
            if (netWeight != null) {
                totalNetWeight = AmountUtil.roundWeightVolume(netWeight.multiply(qty));
            }
        }
        if (bulkOrder != null) {
            this.currency = bulkOrder.getCurrency();
        }
        // 公式：总价 = 报关单价 × 出运数量
        // 规则：金额舍入到2位
        if (customsUnitPrice != null && shipQuantity > 0) {
            totalAmount = AmountUtil.roundMoney(customsUnitPrice)
                .multiply(BigDecimal.valueOf(shipQuantity))
                .setScale(DomainConstants.CALCULATION_SCALE, RoundingMode.HALF_UP);
        } else {
            totalAmount = null;
        }
    }

    public Optional<BulkShipmentItem> findItem(Long itemId) {
        if (itemId == null) {
            return Optional.empty();
        }
        return this.items.stream()
            .filter(item -> item.hasTheSameId(itemId))
            .findFirst();
    }

    public BulkShipmentItem createNewItem() {
        var item = new BulkShipmentItem();
        item.setBulkShipment(this);
        this.items.add(item);
        return item;
    }

    public void removeItems(List<Long> itemIds) {
        this.items.removeIf(item -> itemIds.contains(item.getId()));
        this.tidy();
    }

    // 公式：总成本(USD) = 物料成本 + 加工成本 + 运输成本 + 佣金1 + 佣金2 + 税金 + 其他杂费 + 物料出口运费
    // 规则：金额先舍入到2位，结果保留2位
    public void calculateTotalCostUsd() {
        this.totalCostUsd = AmountUtil.roundMoney(
            AmountUtil.roundMoney(this.materialCostUsd)
                .add(AmountUtil.roundMoney(this.processingCostUsd))
                .add(AmountUtil.roundMoney(this.shippingCostUsd))
                .add(AmountUtil.roundMoney(this.commissionCost1Usd))
                .add(AmountUtil.roundMoney(this.commissionCost2Usd))
                .add(AmountUtil.roundMoney(this.allocatedTaxCostUsd))
                .add(AmountUtil.roundMoney(this.allocatedOtherCostUsd))
                .add(AmountUtil.roundMoney(this.allocatedMaterialExportCostUsd))
        );
    }

    public void settle(BigDecimal unitPrice, BigDecimal totalFeeAmount, String remark) {
        this.settledQty = this.shipQuantity;
        this.settledUnitPrice = AmountUtil.roundMoney(unitPrice);
        this.settlementRemark = remark;
        this.totalFeeAmount = totalFeeAmount != null ? AmountUtil.roundMoney(totalFeeAmount) : BigDecimal.ZERO.setScale(DomainConstants.CALCULATION_SCALE, RoundingMode.HALF_UP);
        calculateSettlementAmount();
    }

    public void markSettled() {
        this.isSettled = true;
    }

public void revokeSettlement() {
        this.settlementId = null;
        this.settledQty = null;
        this.settledUnitPrice = null;
        this.settledAmount = null;
 this.totalFeeAmount = BigDecimal.ZERO;
        this.feeAmountForCost = BigDecimal.ZERO;
        this.allocatedFeeAmount = BigDecimal.ZERO;
        this.invoiceUnitPrice = null;
        this.settlementRemark = null;
        this.isSettled = false;
    }

    // ====== 关税结算方法 ======

    // 规则：关税结算金额由用户填写实际税金
    public void settleTariff(BigDecimal amount) {
        this.tariffSettlementAmount = amount != null ? AmountUtil.roundMoney(amount) : BigDecimal.ZERO;
    }

    // 规则：关税结算提交时标记已结算
    public void markTariffSettled() {
        this.isTariffSettled = true;
    }

    // 规则：撤销关税结算时清空所有关税结算数据
    public void revokeTariffSettlement() {
        this.tariffSettlementId = null;
        this.tariffSettlementAmount = null;
        this.isTariffSettled = false;
        this.tariffFeeAmount = BigDecimal.ZERO;
    }

    public void calculateSettlementAmount() {
        if (settledQty != null && settledQty > 0 && settledUnitPrice != null) {
            settledAmount = AmountUtil.roundMoney(settledUnitPrice)
                .multiply(BigDecimal.valueOf(settledQty))
                .setScale(DomainConstants.CALCULATION_SCALE, RoundingMode.HALF_UP);
        }
        // 规则：开票单价保持13位截断（税务合规）
        if (settledQty != null && settledQty > 0 && settledAmount != null) {
            BigDecimal total = AmountUtil.roundMoney(settledAmount)
                .add(AmountUtil.roundMoney(totalFeeAmount))
                .add(AmountUtil.roundMoney(allocatedFeeAmount));
            invoiceUnitPrice = total.divide(BigDecimal.valueOf(settledQty), DomainConstants.INVOICE_UNIT_PRICE_SCALE, RoundingMode.DOWN);
        }
    }

// 公式：加工成本 = 结算金额 + 入成本扣补款 + 费用分摊
    // 公式：去税加工成本 = 加工成本 ÷ (1 + 税率/100)
    // 规则：使用冗余税率字段，仅人民币+有税率时计算去税成本，否则去税成本等于原成本
    public void calculateProcessingCost() {
        this.processingCost = AmountUtil.roundMoney(
            AmountUtil.roundMoney(this.settledAmount != null ? this.settledAmount : BigDecimal.ZERO)
                .add(AmountUtil.roundMoney(this.feeAmountForCost != null ? this.feeAmountForCost : BigDecimal.ZERO))
                .add(AmountUtil.roundMoney(this.allocatedFeeAmount != null ? this.allocatedFeeAmount : BigDecimal.ZERO))
        );

        var currency = this.productionSchedule != null ? this.productionSchedule.getCurrency() : null;
        var taxRate = this.processingTaxRate;
        if (Money.isRmb(currency) && taxRate != null && taxRate.compareTo(BigDecimal.ZERO) > 0) {
            var divisor = BigDecimal.ONE.add(taxRate.divide(BigDecimal.valueOf(100), DomainConstants.CALCULATION_SCALE, RoundingMode.HALF_UP));
            this.processingCostWithoutTax = AmountUtil.roundMoney(this.processingCost.divide(divisor, DomainConstants.CALCULATION_SCALE, RoundingMode.HALF_UP));
        } else {
            this.processingCostWithoutTax = this.processingCost;
        }
    }

    // 公式：收汇金额 = 出口单价 × 出运数量
    // 规则：金额舍入到2位
    public BigDecimal getForexExchangeAmount() {
        if (this.shippingUnitPrice == null || this.shipQuantity == null || this.shipQuantity <= 0) {
            return BigDecimal.ZERO.setScale(DomainConstants.CALCULATION_SCALE, RoundingMode.HALF_UP);
        }
        return AmountUtil.roundMoney(this.shippingUnitPrice)
            .multiply(BigDecimal.valueOf(this.shipQuantity))
            .setScale(DomainConstants.CALCULATION_SCALE, RoundingMode.HALF_UP);
    }

}
