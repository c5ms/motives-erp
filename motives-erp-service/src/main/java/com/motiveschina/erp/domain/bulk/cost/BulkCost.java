package com.motiveschina.erp.domain.bulk.cost;

import com.motiveschina.erp.domain.shipment.exp.BulkShipment;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.style.Style;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AmountUtil;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.hibernate.annotations.Type;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 走货成本单
 * <p>
 * 大货出货成本核算单据，汇总一个款式+客户的多批出货总成本。
 * </p>
 *
 * <h3>业务定位</h3>
 * <ul>
 *   <li>定位：成本核算单据（聚合根）</li>
 *   <li>中文：走货成本单</li>
 *   <li>维度：款式 + 客户</li>
 *   <li>用户：成本核算员、财务人员</li>
 * </ul>
 *
 * <h3>职责</h3>
 * <ul>
 *   <li>汇总物料成本、加工成本、船务成本、佣金、税金、其他费用</li>
 *   <li>计算总成本(USD)、利润、利润率</li>
 *   <li>管理汇率转换</li>
 *   <li>分摊成本到出货单</li>
 * </ul>
 */
@Table(name = "bulk_cost")
@Entity
@Getter
@Setter
@FieldNameConstants
public class BulkCost extends AbstractDomainRoot {

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "style_id")
    private Style style;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    // 出运成本（美元），用户填写
    @Column(name = "shipping_cost", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal shippingCost = BigDecimal.ZERO;

    // 佣金成本1（美元），根据佣金比例自动计算
    @Column(name = "commission_cost1", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal commissionCost1 = BigDecimal.ZERO;

    // 佣金成本2（美元），根据佣金比例自动计算
    @Column(name = "commission_cost2", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal commissionCost2 = BigDecimal.ZERO;

    // 佣金比例1（百分比，如5表示5%）
    @Column(name = "commission_rate1", precision = 5, scale = 2)
    private BigDecimal commissionRate1;

    // 佣金比例2（百分比，如5表示5%）
    @Column(name = "commission_rate2", precision = 5, scale = 2)
    private BigDecimal commissionRate2;

    // 物料成本（美元）= sum(materialCosts.consumeAmountUsd)
    @Column(name = "material_cost_usd", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal materialCostUsd = BigDecimal.ZERO;

    // 加工成本（美元）= sum(shipments.processingCostUsd)
    @Column(name = "processing_cost_usd", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal processingCostUsd = BigDecimal.ZERO;

    // 税金成本（美元）= sum(materialCosts.taxAmountUsd)
    @Column(name = "tax_cost_usd", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal taxCostUsd = BigDecimal.ZERO;

    // 总成本（美元）= 美金成本合计 + 税金 + 佣金 + 其他杂费
    @Column(name = "total_cost_usd", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalCostUsd = BigDecimal.ZERO;

    // 美金成本合计（美元）= 物料成本(扣税) + 加工成本(扣税) + 出运成本
    @Column(name = "core_cost_usd", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal coreCostUsd = BigDecimal.ZERO;

    // 出口报关日期
    @Column(name = "customs_acceptance_date")
    private LocalDate customsAcceptanceDate;

    // 报价GP（毛利，美元）
    @Column(name = "quoted_gp", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal quotedGp;

    // 预算GP（毛利，美元）
    @Column(name = "budget_gp", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal budgetGp;

    // 其他杂费（美元）
    @Column(name = "other_cost", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal otherCost = BigDecimal.ZERO;

    // 物料出运费用（美元），自动汇总，分摊到出货单
    @Column(name = "material_export_cost_usd", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal materialShipmentCostUsd = BigDecimal.ZERO;

    // 收汇金额（美元）
    @Column(name = "foreign_exchange_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal foreignExchangeAmount = BigDecimal.ZERO;

    // 利润（美元）= 收汇金额 - 总成本(USD)
    @Column(name = "profit", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal profit;

    // 利润率（%）= 利润 / 收汇金额 * 100
    @Column(name = "profit_rate", precision = 5, scale = 2)
    private BigDecimal profitRate;

    // 走货总数量 = sum(shipments.shipQuantity)
    @Column(name = "total_ship_quantity")
    private Integer totalShipQuantity = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private BulkCostStatus status = BulkCostStatus.DRAFT;

    @OneToMany(mappedBy = "bulkCost", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BulkMaterialCost> materialCosts = new ArrayList<>();

    @OneToMany(mappedBy = "bulkCost", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BulkShipmentCost> shippingCostDetails = new ArrayList<>();

    // 汇率列表，系统自动获取初始值，用户可修改
    @Type(JsonType.class)
    @Column(name = "exchange_rates", columnDefinition = "JSON")
    private List<BulkCostExchangeRate> exchangeRates = new ArrayList<>();

    public void review() {
        this.status = BulkCostStatus.REVIEW;
    }

    public void effective() {
        this.status = BulkCostStatus.EFFECTIVE;
    }

    public void refuse() {
        this.status = BulkCostStatus.REFUSE;
    }

    public void addMaterialCost(BulkMaterialCost cost) {
        if (!this.materialCosts.contains(cost)) {
            this.materialCosts.add(cost);
            cost.setBulkCost(this);
        }
    }

    public void removeMaterialCost(Long materialCostId) {
        this.materialCosts.removeIf(cost -> cost.hasTheSameId(materialCostId));
    }

    public BulkCostExchangeRate findOrCreateExchangeRate(String currency) {
        return this.exchangeRates.stream()
            .filter(er -> er.getCurrency().equals(currency))
            .findFirst()
            .orElseGet(() -> {
                var er = new BulkCostExchangeRate();
                er.setCurrency(currency);
                this.exchangeRates.add(er);
                return er;
            });
    }

    public void updateExchangeRate(String currency, BigDecimal rate) {
        var er = findOrCreateExchangeRate(currency);
        er.setRate(rate);
    }

    public Map<String, BigDecimal> getRateMap() {
        return this.exchangeRates.stream()
            .filter(BulkCostExchangeRate::hasRate)
            .collect(Collectors.toMap(
                BulkCostExchangeRate::getCurrency,
                BulkCostExchangeRate::getRate
            ));
    }

    // 公式：物料成本(USD) = Σ(mc.consumeAmountUsd + mc.freightCostUsd)
    // 公式：美金成本合计 = 物料成本(USD) + 加工成本(USD) + 出运成本
    // 公式：总成本(USD) = 美金成本合计 + 税金 + 佣金1 + 佣金2 + 其他杂费 + 物料出口费用
    // 规则：所有金额参与计算前先舍入到2位，最终结果保留2位
    public void calculateUsdTotals() {
        this.materialCostUsd = this.materialCosts.stream()
            .map(mc -> {
                var consume = AmountUtil.roundMoney(mc.getConsumeAmountUsd());
                var freight = AmountUtil.roundMoney(mc.getTotalFreightCostUsd());
                return consume.add(freight);
            })
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .setScale(DomainConstants.CALCULATION_SCALE, RoundingMode.HALF_UP);

        this.coreCostUsd = AmountUtil.roundMoney(
            AmountUtil.roundMoney(this.materialCostUsd)
                .add(AmountUtil.roundMoney(this.processingCostUsd))
                .add(AmountUtil.roundMoney(this.shippingCost))
        );

        this.totalCostUsd = AmountUtil.roundMoney(
            AmountUtil.roundMoney(this.coreCostUsd)
                .add(AmountUtil.roundMoney(this.taxCostUsd))
                .add(AmountUtil.roundMoney(this.commissionCost1))
                .add(AmountUtil.roundMoney(this.commissionCost2))
                .add(AmountUtil.roundMoney(this.otherCost))
                .add(AmountUtil.roundMoney(this.materialExportCostUsd))
        );
    }

    public boolean hasAllExchangeRates() {
        return this.exchangeRates.stream().allMatch(BulkCostExchangeRate::hasRate);
    }

    // 公式：利润 = 收汇金额 - 总成本(USD)
    // 公式：利润率 = 利润 / 收汇金额 × 100
    // 规则：金额先舍入到2位，利润率中间计算用2位精度
    public void calculateProfit() {
        if (this.foreignExchangeAmount != null && this.foreignExchangeAmount.compareTo(BigDecimal.ZERO) > 0) {
            var forexRounded = AmountUtil.roundMoney(this.foreignExchangeAmount);
            var totalCostRounded = AmountUtil.roundMoney(this.totalCostUsd);
            this.profit = forexRounded.subtract(totalCostRounded).setScale(DomainConstants.CALCULATION_SCALE, RoundingMode.HALF_UP);
            this.profitRate = AmountUtil.roundMoney(this.profit)
                .divide(forexRounded, DomainConstants.CALCULATION_SCALE, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .setScale(DomainConstants.CALCULATION_SCALE, RoundingMode.HALF_UP);
        } else {
            this.profit = BigDecimal.ZERO.setScale(DomainConstants.CALCULATION_SCALE, RoundingMode.HALF_UP);
            this.profitRate = BigDecimal.ZERO.setScale(DomainConstants.CALCULATION_SCALE, RoundingMode.HALF_UP);
        }
    }

    // 公式：佣金成本 = 收汇金额 × 佣金比例
    // 规则：金额先舍入到2位，结果保留2位
    public void calculateCommissionCosts() {
        var forex = AmountUtil.roundMoney(this.foreignExchangeAmount);

        if (forex.compareTo(BigDecimal.ZERO) == 0) {
            this.commissionCost1 = BigDecimal.ZERO.setScale(DomainConstants.CALCULATION_SCALE, RoundingMode.HALF_UP);
            this.commissionCost2 = BigDecimal.ZERO.setScale(DomainConstants.CALCULATION_SCALE, RoundingMode.HALF_UP);
            return;
        }

        var rate1 = this.commissionRate1 != null ? this.commissionRate1 : BigDecimal.ZERO;
        var rate2 = this.commissionRate2 != null ? this.commissionRate2 : BigDecimal.ZERO;

        this.commissionCost1 = forex.multiply(rate1)
            .divide(BigDecimal.valueOf(100), DomainConstants.CALCULATION_SCALE, RoundingMode.HALF_UP)
            .setScale(DomainConstants.CALCULATION_SCALE, RoundingMode.HALF_UP);
        this.commissionCost2 = forex.multiply(rate2)
            .divide(BigDecimal.valueOf(100), DomainConstants.CALCULATION_SCALE, RoundingMode.HALF_UP)
            .setScale(DomainConstants.CALCULATION_SCALE, RoundingMode.HALF_UP);
    }

    public void calculateTotalShipQuantity(List<BulkShipment> shipments) {
        this.totalShipQuantity = shipments.stream()
            .filter(s -> s.getShipQuantity() != null)
            .mapToInt(BulkShipment::getShipQuantity)
            .sum();
    }

    // 规则：按收汇金额比例分摊佣金/其他杂费/物料出运费用/税金到出货单，末条出货取剩余金额（尾差处理）
    // 规则：金额先舍入到2位，比例中间计算用2位精度
    public void allocateCostsToShipments(List<BulkShipment> shipments) {
        if (shipments == null || shipments.isEmpty()) return;

        var totalCommission1 = AmountUtil.roundMoney(this.commissionCost1);
        var totalCommission2 = AmountUtil.roundMoney(this.commissionCost2);
        var totalOther = AmountUtil.roundMoney(this.otherCost);
        var totalFreight = AmountUtil.roundMoney(this.materialExportCostUsd);
        var totalTax = AmountUtil.roundMoney(this.taxCostUsd);

        BigDecimal totalForexUsd = shipments.stream()
            .map(s -> AmountUtil.roundMoney(getShipmentForexUsd(s)))
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (totalForexUsd.compareTo(BigDecimal.ZERO) == 0) {
            shipments.forEach(this::setAllocatedCostsToZero);
            return;
        }

        BigDecimal allocatedCost1Sum = BigDecimal.ZERO;
        BigDecimal allocatedCost2Sum = BigDecimal.ZERO;
        BigDecimal allocatedOtherSum = BigDecimal.ZERO;
        BigDecimal allocatedFreightSum = BigDecimal.ZERO;
        BigDecimal allocatedTaxSum = BigDecimal.ZERO;

        List<BulkShipment> sortedShipments = shipments.stream()
            .sorted((a, b) -> {
                var aForex = AmountUtil.roundMoney(getShipmentForexUsd(a));
                var bForex = AmountUtil.roundMoney(getShipmentForexUsd(b));
                return bForex.compareTo(aForex);
            })
            .toList();

        for (int i = 0; i < sortedShipments.size(); i++) {
            var shipment = sortedShipments.get(i);
            var forexUsd = AmountUtil.roundMoney(getShipmentForexUsd(shipment));

            if (forexUsd.compareTo(BigDecimal.ZERO) == 0) {
                setAllocatedCostsToZero(shipment);
                continue;
            }

            if (i == sortedShipments.size() - 1) {
                shipment.setCommissionCost1Usd(totalCommission1.subtract(allocatedCost1Sum));
                shipment.setCommissionCost2Usd(totalCommission2.subtract(allocatedCost2Sum));
                shipment.setAllocatedOtherCostUsd(totalOther.subtract(allocatedOtherSum));
                shipment.setAllocatedMaterialShipmentCostUsd(totalFreight.subtract(allocatedFreightSum));
                shipment.setAllocatedTaxCostUsd(totalTax.subtract(allocatedTaxSum));
            } else {
                BigDecimal ratio = forexUsd.divide(totalForexUsd, DomainConstants.CALCULATION_SCALE, RoundingMode.HALF_UP);

                BigDecimal allocatedCost1 = AmountUtil.roundMoney(totalCommission1.multiply(ratio));
                BigDecimal allocatedCost2 = AmountUtil.roundMoney(totalCommission2.multiply(ratio));
                BigDecimal allocatedOther = AmountUtil.roundMoney(totalOther.multiply(ratio));
                BigDecimal allocatedFreight = AmountUtil.roundMoney(totalFreight.multiply(ratio));
                BigDecimal allocatedTax = totalTax.multiply(ratio).setScale(2, RoundingMode.HALF_UP);

                shipment.setCommissionCost1Usd(allocatedCost1);
                shipment.setCommissionCost2Usd(allocatedCost2);
                shipment.setAllocatedOtherCostUsd(allocatedOther);
                shipment.setAllocatedMaterialShipmentCostUsd(allocatedFreight);
                shipment.setAllocatedTaxCostUsd(allocatedTax);

                allocatedCost1Sum = allocatedCost1Sum.add(allocatedCost1);
                allocatedCost2Sum = allocatedCost2Sum.add(allocatedCost2);
                allocatedOtherSum = allocatedOtherSum.add(allocatedOther);
                allocatedFreightSum = allocatedFreightSum.add(allocatedFreight);
                allocatedTaxSum = allocatedTaxSum.add(allocatedTax);
            }
        }
    }

    /**
     * 获取出货单收汇金额（USD）
     * <p>
     * 公式：收汇金额 = shippingUnitPrice × shipQuantity
     * <br>
     * 规则：shippingUnitPrice 为海外卖给客户的售价（实际收汇单价）
     * </p>
     */
    private BigDecimal getShipmentForexUsd(BulkShipment shipment) {
        if (shipment == null || shipment.getShippingUnitPrice() == null || shipment.getShipQuantity() == null) return BigDecimal.ZERO;
        return shipment.getShippingUnitPrice().multiply(BigDecimal.valueOf(shipment.getShipQuantity()));
    }

    private void setAllocatedCostsToZero(BulkShipment shipment) {
        if (shipment == null) return;
        shipment.setCommissionCost1Usd(BigDecimal.ZERO.setScale(DomainConstants.CALCULATION_SCALE, RoundingMode.HALF_UP));
        shipment.setCommissionCost2Usd(BigDecimal.ZERO.setScale(DomainConstants.CALCULATION_SCALE, RoundingMode.HALF_UP));
        shipment.setAllocatedOtherCostUsd(BigDecimal.ZERO.setScale(DomainConstants.CALCULATION_SCALE, RoundingMode.HALF_UP));
        shipment.setAllocatedMaterialShipmentCostUsd(BigDecimal.ZERO.setScale(DomainConstants.CALCULATION_SCALE, RoundingMode.HALF_UP));
        shipment.setAllocatedTaxCostUsd(BigDecimal.ZERO.setScale(DomainConstants.CALCULATION_SCALE, RoundingMode.HALF_UP));
        shipment.setAllocatedTaxCostUsd(BigDecimal.ZERO);
    }
}
