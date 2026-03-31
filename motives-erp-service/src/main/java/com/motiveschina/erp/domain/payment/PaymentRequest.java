package com.motiveschina.erp.domain.payment;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.shared.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payment_request")
@Getter
@Setter
@FieldNameConstants
public class PaymentRequest extends AbstractDomainRoot {

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    @Enumerated(EnumType.STRING)
    @Column(name = "biz", length = 30)
    private PaymentRequestBiz biz;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id")
    private Factory factory;

    @Column(name = "currency", length = 20)
    private String currency;

    @Column(name = "payment_method", length = 50)
    private String paymentMethod;

    @Column(name = "total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private PaymentRequestStatus status = PaymentRequestStatus.DRAFT;

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    @Column(name = "remark", length = 500)
    private String remark;

    public void submit() {
        AssertionUtils.must(this.status == PaymentRequestStatus.DRAFT, "只有草稿可提交");
        this.status = PaymentRequestStatus.SUBMITTED;
        this.submittedAt = LocalDateTime.now();
    }

    public void revoke() {
        AssertionUtils.must(this.status == PaymentRequestStatus.SUBMITTED || this.status == PaymentRequestStatus.PAID, "只有已提交或已付款可撤销");
        this.status = PaymentRequestStatus.DRAFT;
        this.submittedAt = null;
        this.paidAt = null;
    }

    public void confirmPayment() {
        AssertionUtils.must(this.status == PaymentRequestStatus.SUBMITTED, "只有已提交可确认付款");
        this.status = PaymentRequestStatus.PAID;
        this.paidAt = LocalDateTime.now();
    }

    public boolean canEdit() {
        return this.status == PaymentRequestStatus.DRAFT;
    }

    public boolean canDelete() {
        return this.status == PaymentRequestStatus.DRAFT;
    }
}