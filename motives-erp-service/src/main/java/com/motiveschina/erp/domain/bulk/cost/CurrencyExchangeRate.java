package com.motiveschina.erp.domain.bulk.cost;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Table(name = "currency_exchange_rate")
@Entity
@Getter
@Setter
@FieldNameConstants
public class CurrencyExchangeRate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipment_cost_id")
    private BulkShipmentCost shipmentCost;

    @Column(name = "currency", length = 20)
    private String currency;

    @Column(name = "rate", precision = DomainConstants.DECIMAL_PRECISION, scale = 4)
    private BigDecimal rate;

    @Column(name = "material_cost_local", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal materialCostLocal = BigDecimal.ZERO;

    @Column(name = "processing_cost_local", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal processingCostLocal = BigDecimal.ZERO;

    @Column(name = "material_cost_usd", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal materialCostUsd = BigDecimal.ZERO;

    @Column(name = "processing_cost_usd", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal processingCostUsd = BigDecimal.ZERO;

    public BigDecimal getTotalCostLocal() {
        return materialCostLocal.add(processingCostLocal);
    }

    public BigDecimal getTotalCostUsd() {
        return materialCostUsd.add(processingCostUsd);
    }

    public void calculateUsdCost() {
        if (rate != null && rate.compareTo(BigDecimal.ZERO) > 0) {
            materialCostUsd = materialCostLocal.multiply(rate).setScale(2, java.math.RoundingMode.HALF_UP);
            processingCostUsd = processingCostLocal.multiply(rate).setScale(2, java.math.RoundingMode.HALF_UP);
        } else {
            materialCostUsd = BigDecimal.ZERO;
            processingCostUsd = BigDecimal.ZERO;
        }
    }

    public boolean hasRate() {
        return rate != null && rate.compareTo(BigDecimal.ZERO) > 0;
    }
}