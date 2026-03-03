package com.motiveschina.erp.domain.delivery.booking;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.partner.Forwarder;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Table(name = "delivery_booking_fee")
@Entity
@Getter
@Setter
@FieldNameConstants
public class DeliveryBookingFee extends AbstractDomainRoot {

    @ManyToOne
    @JoinColumn(name = "delivery_booking_id")
    private DeliveryBooking deliveryBooking;

    @ManyToOne
    @JoinColumn(name = "forwarder_id")
    private Forwarder forwarder;

    @Column(name = "fee_type")
    private String feeType;

    @Column(name = "currency")
    private String currency;

    @Column(name = "expected_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal expectedAmount;

    @Column(name = "actual_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal actualAmount;

    @Column(name = "remark")
    private String remark;

}
