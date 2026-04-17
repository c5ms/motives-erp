package com.motiveschina.erp.domain.bulk.cost;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Table(name = "bulk_shipment_cost_summary_item")
@Entity
@Getter
@Setter
@FieldNameConstants
public class BulkShipmentCostSummaryItem extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "summary_id")
    private BulkShipmentCostSummary summary;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipment_id")
    private BulkShipment shipment;

    @Column(name = "invoice_no", length = 50)
    private String invoiceNo;

    @Column(name = "order_po", length = 100)
    private String orderPo;

    @Column(name = "ship_date")
    private LocalDate shipDate;

    @Column(name = "ship_quantity")
    private Integer shipQuantity;

    @Column(name = "exchange_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = 6)
    private BigDecimal exchangeRate;

    @Column(name = "fabric_cost_usd", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal fabricCostUsd = BigDecimal.ZERO;

    @Column(name = "fabric_cost_original", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal fabricCostOriginal = BigDecimal.ZERO;

    @Column(name = "fabric_cost_original_without_tax", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal fabricCostOriginalWithoutTax = BigDecimal.ZERO;

    @Column(name = "fabric_cost_currency", length = 10)
    private String fabricCostCurrency;

    @Column(name = "accessory_cost_usd", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal accessoryCostUsd = BigDecimal.ZERO;

    @Column(name = "accessory_cost_original", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal accessoryCostOriginal = BigDecimal.ZERO;

    @Column(name = "accessory_cost_original_without_tax", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal accessoryCostOriginalWithoutTax = BigDecimal.ZERO;

    @Column(name = "accessory_cost_currency", length = 10)
    private String accessoryCostCurrency;

    @Column(name = "fabric_cost_rmb", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal fabricCostRmb = BigDecimal.ZERO;

    @Column(name = "accessory_cost_rmb", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal accessoryCostRmb = BigDecimal.ZERO;

    @Column(name = "processing_cost_rmb", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal processingCostRmb = BigDecimal.ZERO;

    @Column(name = "processing_cost_usd", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal processingCostUsd = BigDecimal.ZERO;

    @Column(name = "processing_cost_original", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal processingCostOriginal = BigDecimal.ZERO;

    @Column(name = "processing_cost_original_without_tax", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal processingCostOriginalWithoutTax = BigDecimal.ZERO;

    @Column(name = "processing_cost_currency", length = 10)
    private String processingCostCurrency;

    @Column(name = "processing_cost_with_tax_rmb", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal processingCostWithTaxRmb = BigDecimal.ZERO;

    @Column(name = "total_usd_cost", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalUsdCost = BigDecimal.ZERO;

    @Column(name = "commission_cost1_usd", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal commissionCost1Usd = BigDecimal.ZERO;

    @Column(name = "commission_cost2_usd", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal commissionCost2Usd = BigDecimal.ZERO;

    @Column(name = "total_rmb_cost", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalRmbCost = BigDecimal.ZERO;

    @OneToMany(mappedBy = "summaryItem", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BulkShipmentCostSummaryCompanyCost> companyCosts = new ArrayList<>();

    public void addCompanyCost(BulkShipmentCostSummaryCompanyCost cost) {
        if (!this.companyCosts.contains(cost)) {
            this.companyCosts.add(cost);
            cost.setSummaryItem(this);
        }
    }

    public void removeCompanyCost(Long costId) {
        this.companyCosts.removeIf(cost -> cost.hasTheSameId(costId));
    }

    public void calculateTotals() {
        this.totalUsdCost = NumberUtil.add(
            this.fabricCostUsd,
            this.accessoryCostUsd
        );

        this.totalRmbCost = NumberUtil.add(
            this.fabricCostOriginalWithoutTax,
            this.accessoryCostOriginalWithoutTax,
            this.processingCostOriginalWithoutTax
        );
    }

    public void clearCompanyCosts() {
        this.companyCosts.clear();
    }
}