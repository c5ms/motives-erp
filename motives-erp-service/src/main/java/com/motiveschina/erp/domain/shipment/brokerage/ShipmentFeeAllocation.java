package com.motiveschina.erp.domain.shipment.commission;

import com.motiveschina.erp.domain.bulk.cost.BulkCost;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.shipment.bulk.BulkShipment;
import com.motiveschina.erp.domain.shipment.material.MaterialExport;
import com.motiveschina.erp.domain.shipment.bulk.BulkShipmentOrder;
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
public class ShipmentFeeAllocation extends AbstractDomainRoot {

    @Column(name = "bulk_shipment_id", insertable = false, updatable = false)
    private Long bulkShipmentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_shipment_id")
    private BulkShipment bulkShipment;

    @Column(name = "material_export_id", insertable = false, updatable = false)
    private Long materialExportId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_export_id")
    private MaterialExport materialExport;

    @Column(name = "bulk_shipment_order_id")
    private Long bulkShipmentOrderId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_shipment_order_id", insertable = false, updatable = false)
    private BulkShipmentOrder bulkShipmentOrder;

    @Column(name = "shipment_fee_id")
    private Long shipmentFeeId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipment_fee_id", insertable = false, updatable = false)
    private ShipmentFee shipmentFee;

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
