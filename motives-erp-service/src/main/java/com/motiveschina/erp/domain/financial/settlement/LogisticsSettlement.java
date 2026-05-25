package com.motiveschina.erp.domain.financial.settlement;

import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.shipment.logistics.LogisticsAcceptance;
import com.motiveschina.erp.domain.financial.payment.PaymentRequest;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.partner.Forwarder;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import com.motiveschina.erp.framework.utils.AmountUtil;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "logistics_settlement")
@Getter
@Setter
@FieldNameConstants
public class LogisticsSettlement extends AbstractDomainRoot {

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "logistics_acceptance_id")
    private LogisticsAcceptance logisticsAcceptance;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payer_id")
    private Company payer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payee_id")
    private Forwarder payee;

    @Column(name = "currency", length = 20)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private LogisticsSettlementStatus status = LogisticsSettlementStatus.DRAFT;

    @Column(name = "total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount;

    @OneToMany(mappedBy = "settlement", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LogisticsSettlementFee> settlementFees = new ArrayList<>();

    @Column(name = "remark", length = 500)
    private String remark;

    @Column(name = "invoice_remark", length = 500)
    private String invoiceRemark;

    @Column(name = "settlement_date")
    private LocalDate settlementDate;

    @Column(name = "settler", length = 50)
    private String settler;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_request_id")
    private PaymentRequest paymentRequest;

    @Column(name = "is_paid", columnDefinition = "boolean default false")
    private Boolean isPaid = false;

    public static LogisticsSettlement create(LogisticsAcceptance logisticsAcceptance,
                                             Company payer,
                                             Forwarder payee,
                                             String currency) {
        var settlement = new LogisticsSettlement();
        settlement.setLogisticsAcceptance(logisticsAcceptance);
        settlement.setPayer(payer);
        settlement.setPayee(payee);
        settlement.setCurrency(currency);
        return settlement;
    }

    public void calculateTotalAmount() {
        this.totalAmount = this.settlementFees.stream()
            .map(LogisticsSettlementFee::getActualAmount)
            .filter(Objects::nonNull)
            .map(AmountUtil::roundMoney)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void addFee(LogisticsSettlementFee fee) {
        fee.setSettlement(this);
        this.settlementFees.add(fee);
    }

    public void removeFee(Long feeId) {
        this.settlementFees.removeIf(fee -> fee.hasTheSameId(feeId));
    }

    public void attachToPaymentRequest(PaymentRequest paymentRequest) {
        AssertionUtils.must(this.status == LogisticsSettlementStatus.EFFECTIVE,
            "结算单状态不正确");
        AssertionUtils.must(!Boolean.TRUE.equals(this.isPaid), "结算单已付款");
        AssertionUtils.must(this.paymentRequest == null, "结算单已关联其他付款申请");
        AssertionUtils.must(this.payee != null
                && this.payee.getId().equals(paymentRequest.getForwarder().getId()),
            "收款方不一致");
        AssertionUtils.must(this.currency != null
            && this.currency.equals(paymentRequest.getCurrency()), "币种不一致");
        this.paymentRequest = paymentRequest;
    }

    public void detachFromPaymentRequest(PaymentRequest paymentRequest) {
        AssertionUtils.must(this.paymentRequest != null
                && this.paymentRequest.getId().equals(paymentRequest.getId()),
            "结算单未关联该付款申请");
        AssertionUtils.must(!Boolean.TRUE.equals(this.isPaid), "结算单已付款，无法移除");
        this.paymentRequest = null;
    }

    public void markPaid() {
        AssertionUtils.must(this.status == LogisticsSettlementStatus.EFFECTIVE,
            "结算单状态不正确");
        AssertionUtils.must(!Boolean.TRUE.equals(this.isPaid), "结算单已付款");
        AssertionUtils.must(this.paymentRequest != null, "结算单未关联付款申请");
        this.isPaid = true;
    }

    public void revokePayment() {
        AssertionUtils.must(Boolean.TRUE.equals(this.isPaid), "结算单未付款");
        this.paymentRequest = null;
        this.isPaid = false;
    }

    public boolean canEdit() {
        return this.status == LogisticsSettlementStatus.DRAFT
            || this.status == LogisticsSettlementStatus.CANCELED;
    }
}
