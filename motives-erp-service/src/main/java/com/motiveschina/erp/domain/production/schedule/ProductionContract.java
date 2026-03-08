package com.motiveschina.erp.domain.production.schedule;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.model.ContractAmount;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.shared.no.OrderNoJpaConverter;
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

@Entity
@Table(name = "production_contract")
@Getter
@Setter
@FieldNameConstants
public class ProductionContract extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id")
    private Factory factory;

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
    @JoinColumn(name = "receiving_factory_id")
    private Factory receivingFactory;

    @Column(name = "payment_currency", length = 50)
    private String paymentCurrency;

    @Column(name = "payment_term", length = 100)
    private String paymentTerm;

    @Column(name = "total_quantity")
    private Integer totalQuantity = 0;

    public void submit() {
        AssertionUtils.must(this.status == ProductionContractStatus.DRAFT || this.status == ProductionContractStatus.REVOKED, "加工合同状态无效");
        AssertionUtils.must(isCompleted(), "合同信息不完整");
        this.status = ProductionContractStatus.EFFECTIVE;
    }

    public void validateSchedules(List<ProductionSchedule> schedules) {
        if (schedules == null || schedules.isEmpty()) {
            return;
        }
        for (ProductionSchedule schedule : schedules) {
            AssertionUtils.must(schedule.getCurrency() == null || schedule.getCurrency().equals(this.paymentCurrency),
                "排产 [" + schedule.getId() + "] 币种与合同币种不一致");
            AssertionUtils.must(schedule.getQuantity() != null && schedule.getQuantity() > 0,
                "排产 [" + schedule.getId() + "] 数量未设定");
            AssertionUtils.must(schedule.getUnitPrice() != null && schedule.getUnitPrice().compareTo(java.math.BigDecimal.ZERO) > 0,
                "排产 [" + schedule.getId() + "] 单价未设定");
        }
    }

    public boolean isCompleted() {
        return this.factory != null
            && this.company != null
            && (this.clause != null || (this.clauseContent != null && !this.clauseContent.isBlank()));
    }

    public void revoke() {
        AssertionUtils.must(this.status == ProductionContractStatus.EFFECTIVE, "加工合同状态无效");
        this.status = ProductionContractStatus.REVOKED;
    }

    public boolean canDelete() {
        return this.status == ProductionContractStatus.DRAFT || this.status == ProductionContractStatus.REVOKED;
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
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .setScale(DomainConstants.DECIMAL_SCALE, java.math.RoundingMode.HALF_UP);

        this.extraAmount = schedules.stream()
            .map(ProductionSchedule::getFees)
            .filter(java.util.Objects::nonNull)
            .flatMap(List::stream)
            .map(ProductionContractFee::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .setScale(DomainConstants.DECIMAL_SCALE, java.math.RoundingMode.HALF_UP);

        this.amount = ContractAmount.create(this.productAmount.add(this.extraAmount), this.taxRate);

        this.totalQuantity = schedules.stream()
            .map(ProductionSchedule::getQuantity)
            .filter(java.util.Objects::nonNull)
            .mapToInt(Integer::intValue)
            .sum();
    }

}
