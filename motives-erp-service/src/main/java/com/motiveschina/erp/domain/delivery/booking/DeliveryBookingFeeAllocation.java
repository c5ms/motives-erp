package com.motiveschina.erp.domain.delivery.booking;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Table(name = "delivery_booking_fee_allocation")
@Entity
@Getter
@Setter
@FieldNameConstants
public class DeliveryBookingFeeAllocation extends AbstractDomainRoot {

    @Column(name = "delivery_booking_id", insertable = false, updatable = false)
    private Long deliveryBookingId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "delivery_booking_id")
    private DeliveryBooking deliveryBooking;

    @Column(name = "delivery_booking_fee_id", insertable = false, updatable = false)
    private Long deliveryBookingFeeId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "delivery_booking_fee_id")
    private DeliveryBookingFee deliveryBookingFee;

    @Column(name = "bulk_shipment_id", insertable = false, updatable = false)
    private Long bulkShipmentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_shipment_id")
    private com.motiveschina.erp.domain.bulk.shipment.BulkShipment bulkShipment;

    @Column(name = "material_purchase_shipment_id", insertable = false, updatable = false)
    private Long materialPurchaseShipmentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_purchase_shipment_id")
    private com.motiveschina.erp.domain.material.purchase.MaterialPurchaseShipment materialPurchaseShipment;

    @Column(name = "currency", length = 10)
    private String currency;

    @Column(name = "allocated_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal allocatedAmount;

    @Column(name = "bulk_shipment_cost_id")
    private Long bulkShipmentCostId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_shipment_cost_id", insertable = false, updatable = false)
    private com.motiveschina.erp.domain.bulk.cost.BulkShipmentCost bulkShipmentCost;
}