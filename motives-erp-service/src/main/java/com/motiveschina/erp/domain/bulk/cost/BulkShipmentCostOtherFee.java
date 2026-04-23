package com.motiveschina.erp.domain.bulk.cost;

import com.motiveschina.erp.domain.financial.OtherFee;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Entity
@Table(name = "bulk_shipment_cost_other_fee")
@Getter
@Setter
@FieldNameConstants
public class BulkShipmentCostOtherFee extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cost_id", nullable = false)
    private BulkShipmentCost cost;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "other_fee_id", nullable = false)
    private OtherFee otherFee;

    @Column(name = "amount_usd", precision = 18, scale = 8)
    private BigDecimal amountUsd;
}