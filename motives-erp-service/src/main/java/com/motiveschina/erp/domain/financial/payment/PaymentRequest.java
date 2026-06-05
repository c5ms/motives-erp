package com.motiveschina.erp.domain.financial.payment;

import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.PayeeType;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.production.schedule.ProductionContract;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrder;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.partner.*;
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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "forwarder_id")
    private Forwarder forwarder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "third_company_id")
    private ThirdCompany thirdCompany;

    @Enumerated(EnumType.STRING)
    @Column(name = "payee_type", length = 20)
    private PayeeType payeeType;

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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_order_id")
    private PurchaseOrder purchaseOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "production_contract_id")
    private ProductionContract productionContract;

    @Column(name = "advance_payment_ratio", precision = 5, scale = 2)
    private BigDecimal advancePaymentRatio;

    @Column(name = "contract_total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal contractTotalAmount;

    /**
     * 结算付款申请：本单预付款抵扣合计
     */
    @Column(name = "advance_offset_total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal advanceOffsetTotalAmount;

    /**
     * 预付款申请：已被核销抵扣的合计
     */
    @Column(name = "advance_consumed_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal advanceConsumedAmount;

    /**
     * 预付款申请：剩余可抵扣金额
     */
    @Column(name = "advance_remaining_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal advanceRemainingAmount;

    /**
     * 已付款费用关联扣除金额
     */
    @Column(name = "paid_other_fee_offset_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal paidOtherFeeOffsetAmount;

    /**
     * 申请人ID
     */
    @Column(name = "applicant_id")
    private Long applicantId;

    /**
     * 申请人姓名
     */
    @Column(name = "applicant_name", length = 100)
    private String applicantName;

    /**
     * 申请部门ID（钉钉部门ID）
     */
    @Column(name = "applicant_dept_id")
    private Long applicantDeptId;

    /**
     * 申请部门名称
     */
    @Column(name = "applicant_dept_name", length = 100)
    private String applicantDeptName;

    public void review() {
        this.status = PaymentRequestStatus.REVIEW;
        this.submittedAt = LocalDateTime.now();
    }

    public void effective() {
        this.status = PaymentRequestStatus.EFFECTIVE;
    }

    public void refuse() {
        AssertionUtils.must(this.status == PaymentRequestStatus.REVIEW, "只有审批中可拒绝");
        this.status = PaymentRequestStatus.REFUSE;
    }

    public void revoke() {
        AssertionUtils.must(this.status == PaymentRequestStatus.EFFECTIVE, "只有已生效可撤销");
        this.status = PaymentRequestStatus.REVOKED;
    }

    public void confirmPayment() {
        AssertionUtils.must(this.status == PaymentRequestStatus.EFFECTIVE, "只有已生效可确认付款");
        this.status = PaymentRequestStatus.PAID;
        this.paidAt = LocalDateTime.now();
    }

    public boolean canEdit() {
        return this.status == PaymentRequestStatus.DRAFT;
    }

    public boolean canDelete() {
        return this.status == PaymentRequestStatus.DRAFT;
    }

    public boolean isAdvancePayment() {
        return this.biz == PaymentRequestBiz.PURCHASE_ADVANCE
            || this.biz == PaymentRequestBiz.PRODUCTION_ADVANCE;
    }

    public boolean isLogisticsPayment() {
        return this.biz == PaymentRequestBiz.LOGISTICS;
    }

    public boolean isLogisticsSettlementPayment() {
        return this.biz == PaymentRequestBiz.LOGISTICS_ACCEPTANCE_SETTLEMENT;
    }

    public boolean hasContract() {
        return this.purchaseOrder != null || this.productionContract != null;
    }
}
