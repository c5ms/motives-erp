package com.motiveschina.erp.domain.bulk.cost;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.shared.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.style.Style;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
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

@Table(name = "bulk_shipment_cost")
@Entity
@Getter
@Setter
@FieldNameConstants
    public class BulkShipmentCost extends AbstractDomainRoot {

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "style_id")
    private Style style;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    // 物料成本（原币），已废弃，系统统一使用美元成本
    @Column(name = "material_cost", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal materialCost = BigDecimal.ZERO;

    // 加工成本（原币），已废弃，系统统一使用美元成本
    @Column(name = "processing_cost", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal processingCost = BigDecimal.ZERO;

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

    // 总成本（原币），已废弃，系统统一使用美元成本
    @Column(name = "total_cost", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalCost = BigDecimal.ZERO;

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
    @Column(name = "customs_declaration_date")
    private LocalDate customsDeclarationDate;

    // 报价GP（毛利，美元）
    @Column(name = "quoted_gp", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal quotedGp;

    // 预算GP（毛利，美元）
    @Column(name = "budget_gp", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal budgetGp;

    // 其他杂费（美元）
    @Column(name = "other_cost", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal otherCost = BigDecimal.ZERO;

    // 物料出口费用（美元），自动汇总，分摊到出货单
    @Column(name = "material_export_cost_usd", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal materialExportCostUsd = BigDecimal.ZERO;

    // 收汇金额（美元）
    @Column(name = "foreign_exchange_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal foreignExchangeAmount = BigDecimal.ZERO;

    // 利润（美元）= 收汇金额 - 美金成本合计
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
    private BulkShipmentCostStatus status = BulkShipmentCostStatus.DRAFT;

    @OneToMany(mappedBy = "shipmentCost", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BulkMaterialCost> materialCosts = new ArrayList<>();

    @OneToMany(mappedBy = "shipmentCost", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BulkShipmentCostDetail> shippingCostDetails = new ArrayList<>();

    // 汇率列表，系统自动获取初始值，用户可修改
    @Type(JsonType.class)
    @Column(name = "exchange_rates", columnDefinition = "JSON")
    private List<CurrencyExchangeRate> exchangeRates = new ArrayList<>();

    public void addMaterialCost(BulkMaterialCost cost) {
        if (!this.materialCosts.contains(cost)) {
            this.materialCosts.add(cost);
            cost.setShipmentCost(this);
        }
    }

    public void removeMaterialCost(Long materialCostId) {
        this.materialCosts.removeIf(cost -> cost.hasTheSameId(materialCostId));
    }

    // 公式：物料成本 = Σ(materialCosts.consumeAmountUsd)
    // 公式：总成本 = 物料成本 + 加工成本 + 出运成本 + 佣金成本1
    public void calculateTotalCost() {
        this.materialCost = this.materialCosts.stream()
            .map(BulkMaterialCost::getConsumeAmountUsd)
            .filter(amount -> amount != null)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        this.totalCost = NumberUtil.add(
            this.materialCost,
            this.processingCost,
            this.shippingCost,
            this.commissionCost1
        );
    }

    public CurrencyExchangeRate findOrCreateExchangeRate(String currency) {
        return this.exchangeRates.stream()
            .filter(er -> er.getCurrency().equals(currency))
            .findFirst()
            .orElseGet(() -> {
                var er = new CurrencyExchangeRate();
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
            .filter(CurrencyExchangeRate::hasRate)
            .collect(Collectors.toMap(
                CurrencyExchangeRate::getCurrency,
                CurrencyExchangeRate::getRate
            ));
    }

    // 公式：物料成本(USD) = Σ(mc.consumeAmountUsd + mc.freightCostUsd)
    // 公式：美金成本合计 = 物料成本(USD) + 加工成本(USD) + 出运成本
    // 公式：总成本(USD) = 美金成本合计 + 税金 + 佣金1 + 佣金2 + 其他杂费
    public void calculateUsdTotals() {
        this.materialCostUsd = this.materialCosts.stream()
            .map(mc -> {
                var consume = mc.getConsumeAmountUsd() != null ? mc.getConsumeAmountUsd() : BigDecimal.ZERO;
                var freight = mc.getTotalFreightCostUsd();
                return consume.add(freight);
            })
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        this.coreCostUsd = NumberUtil.add(
            this.materialCostUsd,
            this.processingCostUsd,
            this.shippingCost
        );

        this.totalCostUsd = NumberUtil.add(
            this.coreCostUsd,
            this.taxCostUsd,
            this.commissionCost1,
            this.commissionCost2,
            this.otherCost
        );
    }

    public boolean hasAllExchangeRates() {
        return this.exchangeRates.stream().allMatch(CurrencyExchangeRate::hasRate);
    }

    // 公式：利润 = 收汇金额 - 总成本(USD)
    // 公式：利润率 = 利润 / 收汇金额 × 100
    public void calculateProfit() {
        if (this.foreignExchangeAmount != null && this.foreignExchangeAmount.compareTo(BigDecimal.ZERO) > 0) {
            this.profit = this.foreignExchangeAmount.subtract(this.totalCostUsd != null ? this.totalCostUsd : BigDecimal.ZERO);
            this.profitRate = this.profit
                .divide(this.foreignExchangeAmount, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .setScale(2, RoundingMode.HALF_UP);
        } else {
            this.profit = BigDecimal.ZERO;
            this.profitRate = BigDecimal.ZERO;
        }
    }

    // 公式：佣金成本 = 收汇金额 × 佣金比例 / 100
    public void calculateCommissionCosts() {
        var forex = this.foreignExchangeAmount != null && this.foreignExchangeAmount.compareTo(BigDecimal.ZERO) > 0
            ? this.foreignExchangeAmount : BigDecimal.ZERO;

        if (forex.compareTo(BigDecimal.ZERO) == 0) {
            this.commissionCost1 = BigDecimal.ZERO;
            this.commissionCost2 = BigDecimal.ZERO;
            return;
        }

        var rate1 = this.commissionRate1 != null ? this.commissionRate1 : BigDecimal.ZERO;
        var rate2 = this.commissionRate2 != null ? this.commissionRate2 : BigDecimal.ZERO;

        this.commissionCost1 = forex.multiply(rate1).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        this.commissionCost2 = forex.multiply(rate2).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    public void calculateTotalShipQuantity(List<BulkShipment> shipments) {
        this.totalShipQuantity = shipments.stream()
            .filter(s -> s.getShipQuantity() != null)
            .mapToInt(BulkShipment::getShipQuantity)
            .sum();
    }

    // 规则：按收汇金额比例分摊佣金/其他杂费/物料出口费用到出货单，末条出货取剩余金额（尾差处理）
    public void allocateCostsToShipments(List<BulkShipment> shipments) {
        if (shipments == null || shipments.isEmpty()) return;

        var totalCommission1 = this.commissionCost1 != null ? this.commissionCost1 : BigDecimal.ZERO;
        var totalCommission2 = this.commissionCost2 != null ? this.commissionCost2 : BigDecimal.ZERO;
        var totalOther = this.otherCost != null ? this.otherCost : BigDecimal.ZERO;
        var totalFreight = this.materialExportCostUsd != null ? this.materialExportCostUsd : BigDecimal.ZERO;

        BigDecimal totalForexUsd = shipments.stream()
            .map(this::getShipmentForexUsd)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (totalForexUsd.compareTo(BigDecimal.ZERO) == 0) {
            shipments.forEach(this::setAllocatedCostsToZero);
            return;
        }

        BigDecimal allocatedCost1Sum = BigDecimal.ZERO;
        BigDecimal allocatedCost2Sum = BigDecimal.ZERO;
        BigDecimal allocatedOtherSum = BigDecimal.ZERO;
        BigDecimal allocatedFreightSum = BigDecimal.ZERO;

        List<BulkShipment> sortedShipments = shipments.stream()
            .sorted((a, b) -> {
                var aForex = getShipmentForexUsd(a);
                var bForex = getShipmentForexUsd(b);
                return bForex.compareTo(aForex);
            })
            .toList();

        for (int i = 0; i < sortedShipments.size(); i++) {
            var shipment = sortedShipments.get(i);
            var forexUsd = getShipmentForexUsd(shipment);

            if (forexUsd.compareTo(BigDecimal.ZERO) == 0) {
                setAllocatedCostsToZero(shipment);
                continue;
            }

            if (i == sortedShipments.size() - 1) {
                shipment.setCommissionCost1Usd(totalCommission1.subtract(allocatedCost1Sum));
                shipment.setCommissionCost2Usd(totalCommission2.subtract(allocatedCost2Sum));
                shipment.setAllocatedOtherCostUsd(totalOther.subtract(allocatedOtherSum));
                shipment.setAllocatedMaterialExportCostUsd(totalFreight.subtract(allocatedFreightSum));
            } else {
                BigDecimal ratio = forexUsd.divide(totalForexUsd, 6, RoundingMode.HALF_UP);

                BigDecimal allocatedCost1 = totalCommission1.multiply(ratio).setScale(2, RoundingMode.HALF_UP);
                BigDecimal allocatedCost2 = totalCommission2.multiply(ratio).setScale(2, RoundingMode.HALF_UP);
                BigDecimal allocatedOther = totalOther.multiply(ratio).setScale(2, RoundingMode.HALF_UP);
                BigDecimal allocatedFreight = totalFreight.multiply(ratio).setScale(2, RoundingMode.HALF_UP);

                shipment.setCommissionCost1Usd(allocatedCost1);
                shipment.setCommissionCost2Usd(allocatedCost2);
                shipment.setAllocatedOtherCostUsd(allocatedOther);
                shipment.setAllocatedMaterialExportCostUsd(allocatedFreight);

                allocatedCost1Sum = allocatedCost1Sum.add(allocatedCost1);
                allocatedCost2Sum = allocatedCost2Sum.add(allocatedCost2);
                allocatedOtherSum = allocatedOtherSum.add(allocatedOther);
                allocatedFreightSum = allocatedFreightSum.add(allocatedFreight);
            }
        }
    }

    private BigDecimal getShipmentForexUsd(BulkShipment shipment) {
        if (shipment == null || shipment.getTotalAmount() == null) return BigDecimal.ZERO;
        return shipment.getTotalAmount();
    }

    private void setAllocatedCostsToZero(BulkShipment shipment) {
        if (shipment == null) return;
        shipment.setCommissionCost1Usd(BigDecimal.ZERO);
        shipment.setCommissionCost2Usd(BigDecimal.ZERO);
        shipment.setAllocatedOtherCostUsd(BigDecimal.ZERO);
        shipment.setAllocatedMaterialExportCostUsd(BigDecimal.ZERO);
    }
}
