package com.motiveschina.erp.domain.financial.settlement;

import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingFee;
import com.motiveschina.erp.domain.core.model.FeeType;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Entity
@Table(name = "delivery_booking_settlement_fee")
@Getter
@Setter
@FieldNameConstants
public class DeliveryBookingSettlementFee extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "delivery_booking_settlement_id")
    private DeliveryBookingSettlement settlement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "delivery_booking_fee_id")
    private DeliveryBookingFee deliveryBookingFee;

    @Enumerated(EnumType.STRING)
    @Column(name = "fee_type", length = 20)
    private FeeType feeType;

    @Column(name = "expected_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal expectedAmount;

    @Column(name = "actual_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal actualAmount;

    @Column(name = "remark", length = 500)
    private String remark;

    @Column(name = "is_custom", columnDefinition = "boolean default false")
    private Boolean isCustom = false;

    public static DeliveryBookingSettlementFee from(DeliveryBookingFee fee) {
        var settlementFee = new DeliveryBookingSettlementFee();
        settlementFee.setDeliveryBookingFee(fee);
        settlementFee.setFeeType(fee.getFeeType());
        settlementFee.setExpectedAmount(fee.getExpectedAmount());
        settlementFee.setActualAmount(fee.getActualAmount() != null
            ? fee.getActualAmount() : fee.getExpectedAmount());
        settlementFee.setRemark(fee.getRemark());
        settlementFee.setIsCustom(false);
        return settlementFee;
    }

    public static DeliveryBookingSettlementFee createCustom(FeeType feeType,
                                                              BigDecimal expectedAmount,
                                                              BigDecimal actualAmount,
                                                              String remark) {
        var settlementFee = new DeliveryBookingSettlementFee();
        settlementFee.setFeeType(feeType);
        settlementFee.setExpectedAmount(expectedAmount);
        settlementFee.setActualAmount(actualAmount);
        settlementFee.setRemark(remark);
        settlementFee.setIsCustom(true);
        return settlementFee;
    }
}
