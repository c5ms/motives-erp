package com.motiveschina.erp.domain.production.schedule;

import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.ContractAmount;
import com.motiveschina.erp.domain.core.model.Money;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.clause.Clause;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.file.SysFile;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static com.motiveschina.erp.domain.production.schedule.ProductionContractStatus.*;

@Entity
@Table(name = "production_contract")
@Getter
@Setter
@FieldNameConstants
public class ProductionContract extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "production_factory_id")
    private Factory productionFactory;

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contract_file_id")
    private SysFile contractFile;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private ProductionContractStatus status = ProductionContractStatus.DRAFT;

    @Embedded
    private ContractAmount amount = ContractAmount.empty();

    @Column(name = "extra_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal extraAmount = BigDecimal.ZERO;

    @Column(name = "product_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal productAmount = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "clause_id")
    private Clause clause;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Lob
    @Column(name = "clause_content", columnDefinition = "text")
    private String clauseContent;

    @Column(name = "signing_place", length = 50)
    private String signingPlace;

    @Column(name = "signing_date")
    private LocalDate signingDate;

    @Column(name = "tax_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal taxRate = BigDecimal.ZERO;

    @Column(name = "payment_method", length = 50)
    private String paymentMethod;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_factory_id")
    private Factory paymentFactory;

    @Column(name = "payment_currency", length = 50)
    private String paymentCurrency;

    @Column(name = "payment_term", length = 100)
    private String paymentTerm;

    @Column(name = "total_quantity")
    private Integer totalQuantity = 0;

    @Column(name = "advance_payment_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal advancePaymentAmount = BigDecimal.ZERO;

    @Column(name = "paid_advance_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal paidAdvanceAmount = BigDecimal.ZERO;

    @Column(name = "remaining_advance_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal remainingAdvanceAmount = BigDecimal.ZERO;


    public boolean canDelete() {
        return this.status == DRAFT || this.status == REFUSED || this.status == REVOKED;
    }

    public void reviewing() {
        this.status = REVIEWING;
    }

    public void refused() {
        this.status = REFUSED;
    }

    public void invalidate() {
        this.status = INVALID;
    }

    public void tidy(List<ProductionSchedule> schedules) {
        if (schedules == null || schedules.isEmpty()) {
            this.productAmount = BigDecimal.ZERO;
            this.extraAmount = BigDecimal.ZERO;
            this.amount = ContractAmount.empty();
            this.totalQuantity = 0;
            return;
        }

        this.productAmount = schedules.stream()
            .map(ProductionSchedule::getProductionAmount)
            .filter(java.util.Objects::nonNull)
            .map(amount -> amount.setScale(DomainConstants.CALCULATION_SCALE, java.math.RoundingMode.HALF_UP))
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        this.extraAmount = schedules.stream()
            .map(ProductionSchedule::getFees)
            .filter(java.util.Objects::nonNull)
            .flatMap(List::stream)
            .map(ProductionContractFee::getAmount)
            .map(amount -> amount.setScale(DomainConstants.CALCULATION_SCALE, java.math.RoundingMode.HALF_UP))
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        this.amount = ContractAmount.create(this.productAmount.add(this.extraAmount), this.taxRate);

        this.totalQuantity = schedules.stream()
            .map(ProductionSchedule::getScheduleQty)
            .filter(java.util.Objects::nonNull)
            .mapToInt(Integer::intValue)
            .sum();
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

    public void validateTaxRate() {
        // 规则：人民币税率必须 > 0，非人民币税率必须 = 0
        if (Money.isRmb(this.paymentCurrency)) {
            AssertionUtils.must(this.taxRate != null && this.taxRate.compareTo(BigDecimal.ZERO) > 0, 
                "人民币税率不能为0");
        } else if (this.paymentCurrency != null) {
            AssertionUtils.must(this.taxRate != null && this.taxRate.compareTo(BigDecimal.ZERO) == 0, 
                "非人民币税率必须为0");
        }
    }

}
