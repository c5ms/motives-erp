package com.motiveschina.erp.domain.bulk.cost;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.shared.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.style.Style;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

    @Column(name = "material_cost", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal materialCost = BigDecimal.ZERO;

    @Column(name = "processing_cost", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal processingCost = BigDecimal.ZERO;

    @Column(name = "shipping_cost", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal shippingCost = BigDecimal.ZERO;

    @Column(name = "customs_cost", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal customsCost = BigDecimal.ZERO;

    @Column(name = "commission_cost", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal commissionCost = BigDecimal.ZERO;

    @Column(name = "total_cost", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalCost = BigDecimal.ZERO;

    @Column(name = "material_cost_usd", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal materialCostUsd = BigDecimal.ZERO;

    @Column(name = "processing_cost_usd", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal processingCostUsd = BigDecimal.ZERO;

    @Column(name = "total_cost_usd", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalCostUsd = BigDecimal.ZERO;

    @Column(name = "unit_cost_usd", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal unitCostUsd = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private BulkShipmentCostStatus status = BulkShipmentCostStatus.DRAFT;

    @OneToMany(mappedBy = "shipmentCost", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BulkMaterialCost> materialCosts = new ArrayList<>();

    @OneToMany(mappedBy = "shipmentCost", cascade = CascadeType.ALL, orphanRemoval = true)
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

    public void calculateTotalCostFromShipments(List<BulkShipment> shipments) {
        this.materialCost = shipments.stream()
            .map(BulkShipment::getMaterialCost)
            .filter(cost -> cost != null)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        this.processingCost = shipments.stream()
            .map(BulkShipment::getProcessingCost)
            .filter(cost -> cost != null)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        this.shippingCost = shipments.stream()
            .map(BulkShipment::getShippingCost)
            .filter(cost -> cost != null)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        this.totalCost = NumberUtil.add(
            this.materialCost,
            this.processingCost,
            this.shippingCost,
            this.customsCost,
            this.commissionCost
        );
    }

    public void calculateTotalCost() {
        this.materialCost = this.materialCosts.stream()
            .map(BulkMaterialCost::getConsumeAmount)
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
                er.setShipmentCost(this);
                er.setCurrency(currency);
                this.exchangeRates.add(er);
                return er;
            });
    }

    public void updateExchangeRate(String currency, BigDecimal rate) {
        var er = findOrCreateExchangeRate(currency);
        er.setRate(rate);
    }

    public void calculateUsdCosts() {
        Map<String, BigDecimal> rateMap = new HashMap<>();
        for (var er : this.exchangeRates) {
            if (er.hasRate()) {
                rateMap.put(er.getCurrency(), er.getRate());
            }
        }

        BigDecimal usdMaterialCost = BigDecimal.ZERO;
        BigDecimal usdProcessingCost = BigDecimal.ZERO;

        for (var er : this.exchangeRates) {
            var rate = rateMap.get(er.getCurrency());
            if (rate != null && rate.compareTo(BigDecimal.ZERO) > 0) {
                usdMaterialCost = usdMaterialCost.add(
                    er.getMaterialCostLocal().multiply(rate).setScale(2, RoundingMode.HALF_UP)
                );
                usdProcessingCost = usdProcessingCost.add(
                    er.getProcessingCostLocal().multiply(rate).setScale(2, RoundingMode.HALF_UP)
                );
            }
        }

        this.materialCostUsd = usdMaterialCost;
        this.processingCostUsd = usdProcessingCost;
        this.totalCostUsd = NumberUtil.add(
            this.materialCostUsd,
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

    public void clearExchangeRates() {
        this.exchangeRates.clear();
        this.materialCostUsd = BigDecimal.ZERO;
        this.processingCostUsd = BigDecimal.ZERO;
        this.totalCostUsd = BigDecimal.ZERO;
        this.unitCostUsd = BigDecimal.ZERO;
    }
}