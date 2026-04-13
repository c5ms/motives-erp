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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "delivery_booking_id")
    private DeliveryBooking deliveryBooking;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "delivery_booking_fee_id")
    private DeliveryBookingFee deliveryBookingFee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_shipment_id")
    private com.motiveschina.erp.domain.bulk.shipment.BulkShipment bulkShipment;

    @Column(name = "currency", length = 10)
    private String currency;

    @Column(name = "allocated_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal allocatedAmount;
}