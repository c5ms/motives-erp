package com.motiveschina.erp.domain.bulk.cost;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Table(name = "bulk_shipment_cost_summary")
@Entity
@Getter
@Setter
@FieldNameConstants
public class BulkShipmentCostSummary extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipment_cost_id", unique = true)
    private BulkShipmentCost shipmentCost;

    @Column(name = "total_cost_usd", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalCostUsd = BigDecimal.ZERO;

    @Column(name = "foreign_exchange_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal foreignExchangeAmount = BigDecimal.ZERO;

    @Column(name = "profit", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal profit = BigDecimal.ZERO;

    @Column(name = "profit_rate", precision = 5, scale = 2)
    private BigDecimal profitRate = BigDecimal.ZERO;

    @OneToMany(mappedBy = "summary", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BulkShipmentCostSummaryItem> items = new ArrayList<>();

    public void addItem(BulkShipmentCostSummaryItem item) {
        if (!this.items.contains(item)) {
            this.items.add(item);
            item.setSummary(this);
        }
    }

    public void removeItem(Long itemId) {
        this.items.removeIf(item -> item.hasTheSameId(itemId));
    }

    public void calculateTotals() {
        this.totalCostUsd = this.items.stream()
            .map(BulkShipmentCostSummaryItem::getTotalUsdCost)
            .filter(cost -> cost != null)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (this.foreignExchangeAmount != null && this.foreignExchangeAmount.compareTo(BigDecimal.ZERO) > 0) {
            this.profit = this.foreignExchangeAmount.subtract(this.totalCostUsd);
            this.profitRate = this.profit
                .divide(this.foreignExchangeAmount, 4, java.math.RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .setScale(2, java.math.RoundingMode.HALF_UP);
        } else {
            this.profit = BigDecimal.ZERO;
            this.profitRate = BigDecimal.ZERO;
        }
    }

    public void clearItems() {
        this.items.clear();
    }
}