package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Entity
@Table(name = "purchase_sample_application")
@Getter
@Setter
@FieldNameConstants
public class PurchaseSampleApplication extends AbstractDomainRoot {

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    @Enumerated(EnumType.STRING)
    @Column(name = "sample_category", length = 20)
    private SampleCategory sampleCategory;

    @Enumerated(EnumType.STRING)
    @Column(name = "application_category", length = 20)
    private ApplicationCategory applicationCategory;

    @Column(name = "purchase_manager_id")
    private Long purchaseManagerId;

    @Column(name = "purchase_manager", length = 50)
    private String purchaseManager;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(name = "customer_designated")
    private Boolean customerDesignated;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @Column(name = "department", length = 50)
    private String department;

    @Column(name = "biz_remark", length = 500)
    private String bizRemark;

    @Column(name = "purchase_remark", length = 500)
    private String purchaseRemark;

    @Column(name = "currency", length = 10)
    private String currency;

    @Column(name = "expected_delivery_date")
    private LocalDate expectedDeliveryDate;

    @Column(name = "customer_short_name", length = 50)
    private String customerShortName;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private PurchaseSampleApplicationStatus status = PurchaseSampleApplicationStatus.DRAFT;

    @Column(name = "total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount;

    @Column(name = "total_quantity", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalQuantity;

    @Column(name = "payment_request_id")
    private Long paymentRequestId;

    @OneToMany(mappedBy = "application", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PurchaseSampleDetail> details = new ArrayList<>();

    public void recalculate() {
        // 公式：申请金额合计 = 所有明细样品费申请额之和（排除无费用明细）
        // 公式：申请数量合计 = 所有明细申请数量之和
        BigDecimal amountSum = BigDecimal.ZERO;
        BigDecimal quantitySum = BigDecimal.ZERO;
        for (var detail : details) {
            // 规则：无费用的明细不参与金额计算
            if (detail.getSettlementMethod() != SettlementMethod.NO_FEE) {
                amountSum = amountSum.add(detail.getSampleFeeApplicationAmount() != null ? detail.getSampleFeeApplicationAmount() : BigDecimal.ZERO);
            }
            quantitySum = quantitySum.add(detail.getApplicationQuantity() != null ? detail.getApplicationQuantity() : BigDecimal.ZERO);
        }
        this.totalAmount = amountSum;
        this.totalQuantity = quantitySum;
    }

    public boolean canEdit() {
        // 规则：草稿、已拒绝可编辑；客户指定=否且已提交可编辑
        return this.status == PurchaseSampleApplicationStatus.DRAFT 
            || this.status == PurchaseSampleApplicationStatus.REJECTED
            || (this.status == PurchaseSampleApplicationStatus.SUBMITTED && Boolean.FALSE.equals(this.customerDesignated));
    }

    public boolean canDelete() {
        return this.status == PurchaseSampleApplicationStatus.DRAFT;
    }

    public void submit() {
        AssertionUtils.must(this.status == PurchaseSampleApplicationStatus.DRAFT || this.status == PurchaseSampleApplicationStatus.REJECTED, "只有草稿或已拒绝可提交");
        this.status = PurchaseSampleApplicationStatus.SUBMITTED;
    }

    public void approve() {
        // 规则：客户指定=是时，从SUBMITTED审批；客户指定=否时，从PURCHASE_CONFIRMED审批
        if (Boolean.TRUE.equals(this.customerDesignated)) {
            AssertionUtils.must(this.status == PurchaseSampleApplicationStatus.SUBMITTED, "只有已提交可审批");
        } else {
            AssertionUtils.must(this.status == PurchaseSampleApplicationStatus.PURCHASE_CONFIRMED, "只有采购确认后可审批");
        }
        this.status = PurchaseSampleApplicationStatus.APPROVED;
    }

    public void reject() {
        // 规则：客户指定=是时，从SUBMITTED拒绝；客户指定=否时，从PURCHASE_CONFIRMED拒绝
        if (Boolean.TRUE.equals(this.customerDesignated)) {
            AssertionUtils.must(this.status == PurchaseSampleApplicationStatus.SUBMITTED, "只有已提交可拒绝");
        } else {
            AssertionUtils.must(this.status == PurchaseSampleApplicationStatus.PURCHASE_CONFIRMED, "只有采购确认后可拒绝");
        }
        this.status = PurchaseSampleApplicationStatus.REJECTED;
    }

    public void purchaseConfirm() {
        // 规则：只有已提交且客户指定=否可采购确认
        AssertionUtils.must(this.status == PurchaseSampleApplicationStatus.SUBMITTED, "只有已提交可采购确认");
        AssertionUtils.must(Boolean.FALSE.equals(this.customerDesignated), "只有客户指定=否需要采购确认");
        this.status = PurchaseSampleApplicationStatus.PURCHASE_CONFIRMED;
    }

    public void revoke() {
        // 规则：从SUBMITTED或PURCHASE_CONFIRMED可撤回到DRAFT
        AssertionUtils.must(this.status == PurchaseSampleApplicationStatus.SUBMITTED 
            || this.status == PurchaseSampleApplicationStatus.PURCHASE_CONFIRMED, "只有已提交或采购确认可撤回");
        this.status = PurchaseSampleApplicationStatus.DRAFT;
    }

    public void markPaid(Long paymentRequestId) {
        AssertionUtils.must(this.status == PurchaseSampleApplicationStatus.APPROVED, "只有已审批可标记付款");
        AssertionUtils.must(this.paymentRequestId == null, "已关联付款单，不可重复标记");
        this.paymentRequestId = paymentRequestId;
        this.status = PurchaseSampleApplicationStatus.PAID;
    }

    public void unmarkPaid() {
        AssertionUtils.must(this.status == PurchaseSampleApplicationStatus.PAID, "只有已付款可取消付款标记");
        this.paymentRequestId = null;
        this.status = PurchaseSampleApplicationStatus.APPROVED;
    }

    public Optional<PurchaseSampleDetail> findDetail(Long detailId) {
        return details.stream().filter(d -> d.getId().equals(detailId)).findFirst();
    }

    public PurchaseSampleDetail createDetail() {
        PurchaseSampleDetail detail = new PurchaseSampleDetail();
        detail.setApplication(this);
        details.add(detail);
        return detail;
    }

    public List<PurchaseSampleDetail> removeDetails(List<Long> detailIds) {
        List<PurchaseSampleDetail> removed = new ArrayList<>();
        for (Long id : detailIds) {
            var detail = findDetail(id);
            if (detail.isPresent()) {
                details.remove(detail.get());
                removed.add(detail.get());
            }
        }
        return removed;
    }
}