package com.motiveschina.erp.domain.delivery.booking;

import com.motiveschina.erp.domain.core.model.FeeType;
import com.motiveschina.erp.domain.financial.settlement.DeliveryBookingSettlement;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.partner.Forwarder;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(name = "company_id", insertable = false, updatable = false)
    private Long companyId;

    @Enumerated(EnumType.STRING)
    @Column(name = "fee_type", length = 20)
    private FeeType feeType;

    @Column(name = "currency")
    private String currency;

    @Column(name = "expected_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal expectedAmount;

    @Column(name = "actual_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal actualAmount;

    @Column(name = "remark")
    private String remark;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "delivery_booking_settlement_id")
    private DeliveryBookingSettlement settlement;

    @Column(name = "is_settled", columnDefinition = "boolean default false")
    private Boolean isSettled = false;

    @PrePersist
    @PreUpdate
    public void tidy() {
        if (Boolean.TRUE.equals(this.isSettled)) {
            AssertionUtils.must(this.settlement != null, "已结算的费用必须关联结算单");
        }
    }

}
