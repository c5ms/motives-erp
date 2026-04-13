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

    // 报关成本（美元），用户填写
    @Column(name = "customs_cost", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal customsCost = BigDecimal.ZERO;

    // 佣金成本（美元），用户填写
    @Column(name = "commission_cost", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal commissionCost = BigDecimal.ZERO;

    // 总成本（原币），已废弃，系统统一使用美元成本
    @Column(name = "total_cost", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalCost = BigDecimal.ZERO;

    // 物料成本（美元）= sum(materialCosts.consumeAmountUsd)
    @Column(name = "material_cost_usd", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal materialCostUsd = BigDecimal.ZERO;

    // 税金成本（美元）= sum(materialCosts.taxAmountUsd)
    @Column(name = "tax_cost_usd", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal taxCostUsd = BigDecimal.ZERO;

    // 加工成本（美元）= sum(shipments.processingCostUsd)
    @Column(name = "processing_cost_usd", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal processingCostUsd = BigDecimal.ZERO;

    // 总成本（美元）= 物料成本 + 加工成本 + 出运成本 + 报关成本 + 佣金成本
    @Column(name = "total_cost_usd", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalCostUsd = BigDecimal.ZERO;

    // 单位成本（美元）= 总成本 ÷ 总数量
    @Column(name = "unit_cost_usd", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal unitCostUsd = BigDecimal.ZERO;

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

    public void calculateTotalCost() {
        this.materialCost = this.materialCosts.stream()
            .map(BulkMaterialCost::getConsumeAmountUsd)
            .filter(amount -> amount != null)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        this.totalCost = NumberUtil.add(
            this.materialCost,
            this.processingCost,
            this.shippingCost,
            this.customsCost,
            this.commissionCost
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

    public void calculateUsdTotals() {
        this.materialCostUsd = this.materialCosts.stream()
            .map(BulkMaterialCost::getConsumeAmountUsd)
            .filter(amount -> amount != null)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        this.totalCostUsd = NumberUtil.add(
            this.materialCostUsd,
            this.taxCostUsd,
            this.processingCostUsd,
            this.shippingCost,
            this.customsCost,
            this.commissionCost
        );
    }

    public void calculateUnitCostUsd(Integer totalQuantity) {
        if (totalQuantity != null && totalQuantity > 0 && this.totalCostUsd != null) {
            this.unitCostUsd = this.totalCostUsd.divide(
                BigDecimal.valueOf(totalQuantity),
                2,
                RoundingMode.HALF_UP
            );
        } else {
            this.unitCostUsd = BigDecimal.ZERO;
        }
    }

    public boolean hasAllExchangeRates() {
        return this.exchangeRates.stream().allMatch(CurrencyExchangeRate::hasRate);
    }

    public void calculateProfit() {
        BigDecimal totalUsdCost = NumberUtil.add(this.totalCostUsd, this.otherCost);
        
        if (this.foreignExchangeAmount != null && this.foreignExchangeAmount.compareTo(BigDecimal.ZERO) > 0) {
            this.profit = this.foreignExchangeAmount.subtract(totalUsdCost != null ? totalUsdCost : BigDecimal.ZERO);
            this.profitRate = this.profit
                .divide(this.foreignExchangeAmount, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .setScale(2, RoundingMode.HALF_UP);
        } else {
            this.profit = BigDecimal.ZERO;
            this.profitRate = BigDecimal.ZERO;
        }
    }

    public void calculateTotalShipQuantity(List<BulkShipment> shipments) {
        this.totalShipQuantity = shipments.stream()
            .filter(s -> s.getShipQuantity() != null)
            .mapToInt(BulkShipment::getShipQuantity)
            .sum();
    }
}
