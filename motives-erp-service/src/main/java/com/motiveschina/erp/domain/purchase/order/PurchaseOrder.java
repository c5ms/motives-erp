package com.motiveschina.erp.domain.purchase.order;

import cn.hutool.core.util.StrUtil;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.ContractAmount;
import com.motiveschina.erp.domain.core.model.MaterialCategory;
import com.motiveschina.erp.domain.core.model.PurchasePurpose;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.purchase.schedule.PurchaseSchedule;
import com.motiveschina.erp.domain.sys.clause.Clause;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.file.SysFile;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import com.motiveschina.erp.framework.utils.AmountUtil;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.springframework.lang.NonNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 采购单
 * <p>
 * 采购的执行载体，记录采购计划、执行、结算等完整业务流程。
 * 可直接发起，也可由物料采购申请单转化生成。
 * </p>
 */
@Entity
@Table(name = "purchase_order")
@Getter
@Setter
@FieldNameConstants
public class PurchaseOrder extends AbstractDomainRoot {

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(name = "tax_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal taxRate = BigDecimal.ZERO;

    @Column(name = "currency", length = 50)
    private String currency;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contract_file_id")
    private SysFile contractFile;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "clause_id")
    private Clause clause;

    @Lob
    @Column(name = "clause_content", columnDefinition = "text")
    private String clauseContent;

    @Column(name = "signing_place", length = 50)
    private String signingPlace;

    @Column(name = "signing_date")
    private LocalDate signingDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "material_category", length = 20)
    private MaterialCategory materialCategory;

    @Column(name = "is_customer_specified", columnDefinition = "boolean default false")
    private Boolean isCustomerSpecified = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "purpose", length = 20)
    private PurchasePurpose purpose;

    @Column(name = "payment_method", length = 50)
    private String paymentMethod;

    @Column(name = "payment_term", length = 50)
    private String paymentTerm;

    @Column(name = "incoterms", length = 50)
    private String incoterms;

    @Column(name = "light_source", length = 50)
    private String lightSource;

    @Embedded
    @NonNull
    private ContractAmount amount = ContractAmount.empty();

    @Column(name = "extra_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal extraAmount = BigDecimal.ZERO;

    @Column(name = "purchase_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal purchaseAmount = BigDecimal.ZERO;

    @OneToMany(mappedBy = "purchaseOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PurchaseOrderEntry> entries = new ArrayList<>();

    @OneToMany(mappedBy = "purchaseOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PurchaseOrderFee> fees = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private PurchaseOrderStatus status = PurchaseOrderStatus.DRAFT;

    @Column(name = "requires_advance_payment", columnDefinition = "boolean default false")
    private Boolean requiresAdvancePayment = false;

    @Column(name = "advance_payment_ratio", precision = 5, scale = 2)
    private BigDecimal advancePaymentRatio;

    @Column(name = "advance_payment_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal advancePaymentAmount = BigDecimal.ZERO;

    @Column(name = "paid_advance_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal paidAdvanceAmount = BigDecimal.ZERO;

    @Column(name = "remaining_advance_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal remainingAdvanceAmount = BigDecimal.ZERO;

    public void reviewing() {
        this.status = PurchaseOrderStatus.REVIEWING;
    }

    public void refused() {
        this.status = PurchaseOrderStatus.REFUSED;
    }

    public void submit() {
        this.status = PurchaseOrderStatus.EFFECTIVE;
    }

    public void revoke() {
        this.status = PurchaseOrderStatus.REVOKED;
    }

    public void invalidate() {
        this.status = PurchaseOrderStatus.INVALID;
    }

    public boolean canDelete() {
        return this.status == PurchaseOrderStatus.DRAFT
            || this.status == PurchaseOrderStatus.REVOKED
            || this.status == PurchaseOrderStatus.REFUSED;
    }

    public void addFee(PurchaseOrderFee fee) {
        fee.setPurchaseOrder(this);
        this.fees.add(fee);
    }

    public void removeFee(Long feeId) {
        this.fees.removeIf(fee -> fee.hasTheSameId(feeId));
    }

    public boolean isMatch(PurchaseSchedule purchaseSchedule) {
        return this.supplier.hasTheSameId(purchaseSchedule.getSupplier())
            && this.customer.hasTheSameId(purchaseSchedule.getCustomer())
            && this.purpose == purchaseSchedule.getPurpose()
            && StrUtil.equalsIgnoreCase(this.currency, purchaseSchedule.getCurrency())
            && this.materialCategory == purchaseSchedule.getMaterial().getCategory()
            && Objects.equals(this.isCustomerSpecified, purchaseSchedule.getIsCustomerSpecified());
    }

    /**
     * 根据采购计划，生成合同明细
     * <p>
     * 业务规则：按物料+单价聚合，同物料同单价的采购计划合并到一个采购单条目
     * 状态约束：仅允许在草稿或撤销状态下修改合同明细
     *
     * @param purchaseSchedules 要签订到该合同的采购计划
     */
    public void bindSchedules(List<PurchaseSchedule> purchaseSchedules) {
        if (this.status != PurchaseOrderStatus.DRAFT && this.status != PurchaseOrderStatus.REVOKED) {
            throw new IllegalStateException("仅允许在草稿或撤销状态下修改合同明细");
        }

        setScheduleReferences(purchaseSchedules);
        rebuildEntries(purchaseSchedules);
        calculateTotalAmount();
    }

    private void setScheduleReferences(List<PurchaseSchedule> purchaseSchedules) {
        purchaseSchedules.forEach(schedule -> schedule.setPurchaseOrder(this));
    }

    private void rebuildEntries(List<PurchaseSchedule> purchaseSchedules) {
        var newEntries = new ArrayList<PurchaseOrderEntry>();

        for (PurchaseSchedule schedule : purchaseSchedules) {
            var matchedEntry = newEntries.stream()
                .filter(entry -> entry.isMatch(schedule))
                .findFirst()
                .orElseGet(() -> {
                    var newEntry = PurchaseOrderEntry.create(this, schedule);
                    newEntries.add(newEntry);
                    return newEntry;
                });

            matchedEntry.merge(schedule);
            matchedEntry.tidy();
            schedule.setPurchaseOrderEntry(matchedEntry);
        }

        this.entries.clear();
        this.entries.addAll(newEntries);
    }

    private void calculateTotalAmount() {
        var totalAmountWithTax = this.entries.stream()
            .map(PurchaseOrderEntry::getContractAmount)
            .map(ContractAmount::getTotalAmountWithTax)
            .map(AmountUtil::roundMoney)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.amount = ContractAmount.create(totalAmountWithTax, this.taxRate);
    }

    public void addAdvancePayment(BigDecimal amount) {
        AssertionUtils.must(amount != null && amount.compareTo(BigDecimal.ZERO) > 0, "预付款金额必须大于0");
        AssertionUtils.must(this.remainingAdvanceAmount.compareTo(amount) >= 0, "预付款金额不能超过剩余金额");
        this.paidAdvanceAmount = this.paidAdvanceAmount.add(amount);
        this.remainingAdvanceAmount = this.remainingAdvanceAmount.subtract(amount);
    }

    public void revokeAdvancePayment(BigDecimal amount) {
        AssertionUtils.must(amount != null && amount.compareTo(BigDecimal.ZERO) > 0, "预付款金额必须大于0");
        this.paidAdvanceAmount = this.paidAdvanceAmount.subtract(amount);
        this.remainingAdvanceAmount = this.remainingAdvanceAmount.add(amount);
    }

    public void setAdvancePaymentAmount(BigDecimal advancePaymentAmount) {
        this.advancePaymentAmount = advancePaymentAmount;
        this.remainingAdvanceAmount = advancePaymentAmount.subtract(this.paidAdvanceAmount);
    }


}
