package com.motiveschina.erp.domain.bulk.cost;

import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.material.MaterialCategory;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Table(name = "bulk_shipment_cost_summary_company_cost")
@Entity
@Getter
@Setter
@FieldNameConstants
public class BulkShipmentCostSummaryCompanyCost extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "summary_item_id")
    private BulkShipmentCostSummaryItem summaryItem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;

    @Column(name = "company_name", length = 100)
    private String companyName;

    @Enumerated(EnumType.STRING)
    @Column(name = "cost_type", length = 20)
    private CostType costType;

    @Column(name = "amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal amount = BigDecimal.ZERO;

    @Column(name = "amount_usd", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal amountUsd = BigDecimal.ZERO;

    @Column(name = "currency", length = 10)
    private String currency;

    public enum CostType {
        FABRIC,
        ACCESSORY,
        PROCESSING,
        SHIPPING
    }
}