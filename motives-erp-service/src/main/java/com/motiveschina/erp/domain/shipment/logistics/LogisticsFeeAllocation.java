package com.motiveschina.erp.domain.shipment.logistics;

import com.motiveschina.erp.domain.bulk.cost.BulkCost;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.shipment.exp.BulkShipment;
import com.motiveschina.erp.domain.shipment.exp.MaterialShipment;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Table(name = "logistics_fee_allocation")
@Entity
@Getter
@Setter
@FieldNameConstants
public class LogisticsFeeAllocation extends AbstractDomainRoot {

    @Column(name = "logistics_acceptance_id", insertable = false, updatable = false)
    private Long logisticsAcceptanceId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "logistics_acceptance_id")
    private LogisticsAcceptance logisticsAcceptance;

    @Column(name = "logistics_fee_id", insertable = false, updatable = false)
    private Long logisticsFeeId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "logistics_fee_id")
    private LogisticsFee logisticsFee;

    @Column(name = "bulk_shipment_id", insertable = false, updatable = false)
    private Long bulkShipmentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_shipment_id")
    private BulkShipment bulkShipment;

    @Column(name = "material_shipment_id", insertable = false, updatable = false)
    private Long materialShipmentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_shipment_id")
    private MaterialShipment materialShipment;

    @Column(name = "currency", length = 10)
    private String currency;

    @Column(name = "allocated_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal allocatedAmount;

    @Column(name = "bulk_cost_id")
    private Long bulkShipmentCostId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_cost_id", insertable = false, updatable = false)
    private BulkCost bulkCost;
}
