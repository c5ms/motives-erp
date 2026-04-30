package com.motiveschina.erp.domain.financial.payment;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Entity
@Table(name = "payment_request_settlement_offset")
@Getter
@Setter
@FieldNameConstants
public class PaymentRequestSettlementOffset extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "settlement_payment_request_id", nullable = false)
    private PaymentRequest settlementPaymentRequest;

    @Column(name = "settlement_type", length = 30, nullable = false)
    private String settlementType;

    @Column(name = "settlement_id", nullable = false)
    private Long settlementId;

    @Column(name = "contract_id", nullable = false)
    private Long contractId;

    @Column(name = "offset_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE, nullable = false)
    private BigDecimal offsetAmount;
}
