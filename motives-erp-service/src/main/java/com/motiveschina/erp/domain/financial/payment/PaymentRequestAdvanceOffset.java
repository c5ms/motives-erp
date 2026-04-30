package com.motiveschina.erp.domain.financial.payment;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Entity
@Table(name = "payment_request_advance_offset",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_pr_adv_offset",
        columnNames = {"settlement_payment_request_id", "advance_payment_request_id"}
    ))
@Getter
@Setter
@FieldNameConstants
public class PaymentRequestAdvanceOffset extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "settlement_payment_request_id", nullable = false)
    private PaymentRequest settlementPaymentRequest;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "advance_payment_request_id", nullable = false)
    private PaymentRequest advancePaymentRequest;

    @Column(name = "amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE, nullable = false)
    private BigDecimal amount;
}
