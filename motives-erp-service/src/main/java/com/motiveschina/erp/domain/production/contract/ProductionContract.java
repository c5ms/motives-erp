package com.motiveschina.erp.domain.production.contract;

import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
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
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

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

    @OneToMany(mappedBy = "contract", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductionContractItem> items = new ArrayList<>();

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

    public boolean isCompleted() {
        return this.factory != null
               && this.items != null && !this.items.isEmpty()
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

    public void tidy() {
        if (this.items == null || this.items.isEmpty()) {
            this.productAmount = BigDecimal.ZERO;
            this.extraAmount = BigDecimal.ZERO;
            this.amount = ContractAmount.empty();
            this.totalQuantity = 0;
            return;
        }
        for (ProductionContractItem item : this.items) {
            item.tidy();
        }

        this.productAmount = this.items.stream()
            .map(ProductionContractItem::getTotalAmount)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);

        this.extraAmount = this.items.stream()
            .map(ProductionContractItem::getExtraAmount)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);

        this.amount = ContractAmount.create(this.productAmount.add(this.extraAmount), this.taxRate);

        this.totalQuantity = this.items.stream()
            .map(ProductionContractItem::getQuantity)
            .filter(Objects::nonNull)
            .mapToInt(Integer::intValue)
            .sum();
    }

    public void addItemsFromSchedules(List<ProductionSchedule> schedules) {
        AssertionUtils.must(this.status == ProductionContractStatus.DRAFT || this.status == ProductionContractStatus.REVOKED, "加工合同状态无效");
        var existingScheduleIds = this.items.stream()
            .map(ProductionContractItem::getScheduleId)
            .collect(Collectors.toSet());

        var newItems = new ArrayList<ProductionContractItem>();
        for (ProductionSchedule schedule : schedules) {
            if (existingScheduleIds.contains(schedule.getId())) {
                continue;
            }
            AssertionUtils.must(Objects.equals(schedule.getFactory().getId(), this.factory.getId()), "合同项必须属于指定的合同");
            AssertionUtils.must(Objects.isNull(schedule.getCurrency()) || Objects.equals(schedule.getCurrency(), this.paymentCurrency), "无法添加与当前合同付款币种不一致的排产");

            var item = new ProductionContractItem();
            item.setContract(this);
            item.setScheduleId(schedule.getId());
            item.setBulkOrderId(schedule.getBulkOrderId());
            item.setQuantity(schedule.getQuantity());
            item.setUnitPrice(schedule.getUnitPrice());
            item.tidy();
            newItems.add(item);
        }

        this.items.addAll(newItems);
        this.tidy();
    }

    public void removeItem(Long itemId) {
        AssertionUtils.must(this.status == ProductionContractStatus.DRAFT || this.status == ProductionContractStatus.REVOKED, "加工合同状态无效");
        this.items.stream()
            .filter(i -> Objects.equals(i.getId(), itemId))
            .findFirst()
            .ifPresent(i -> {
                this.items.remove(i);
                this.tidy();
            });

    }

}
