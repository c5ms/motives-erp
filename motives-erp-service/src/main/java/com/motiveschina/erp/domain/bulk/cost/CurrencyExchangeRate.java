package com.motiveschina.erp.domain.bulk.cost;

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

    @Column(name = "rate", precision = 12, scale = 4)
    private BigDecimal rate;

    @Column(name = "material_cost_local", precision = 18, scale = 4)
    private BigDecimal materialCostLocal = BigDecimal.ZERO;

    @Column(name = "processing_cost_local", precision = 18, scale = 4)
    private BigDecimal processingCostLocal = BigDecimal.ZERO;

    public boolean hasRate() {
        return rate != null && rate.compareTo(BigDecimal.ZERO) > 0;
    }
}