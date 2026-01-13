package com.motiveschina.erp.domain.production;

import com.motiveschina.erp.domain.common.clause.Clause;
import com.motiveschina.erp.domain.common.company.CompanyProfile;
import com.motiveschina.erp.domain.common.file.SysFile;
import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.domain.plan.production.ProductionSchedule;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.domain.shared.no.NoJpaConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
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
    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "加工合同状态无效");
    public static final ErrorCode INVALID_INFO = SimpleErrorCode.of("INVALID_INFO", "合同信息不完整");
    public static final ErrorCode CANNOT_DELETE = SimpleErrorCode.of("CANNOT_DELETE", "只有草稿或撤销状态的合同可以删除");
    public static final ErrorCode CURRENCY_MISMATCH = SimpleErrorCode.of("CURRENCY_MISMATCH", "无法添加与当前合同付款币种不一致的排产");

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id", nullable = false)
    private Factory factory;

    @Convert(converter = NoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private No no;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contract_file_id")
    private SysFile contractFile;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ProductionContractStatus status = ProductionContractStatus.DRAFT;

    @Embedded
    private ProductionContractAmount amount = ProductionContractAmount.empty();

    @Column(name = "extra_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal extraAmount = BigDecimal.ZERO;

    @Column(name = "product_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal productAmount = BigDecimal.ZERO;

    @OneToMany(mappedBy = "contract", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductionContractItem> items = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_profile_id")
    private CompanyProfile companyProfile;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "clause_id")
    private Clause clause;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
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

    @Column(name = "total_quantity", nullable = false)
    private Integer totalQuantity = 0;

    public void submit() {
        AssertionUtils.must(this.status == ProductionContractStatus.DRAFT || this.status == ProductionContractStatus.REVOKED, INVALID_STATUS);
        AssertionUtils.must(isCompleted(), INVALID_INFO);
        this.status = ProductionContractStatus.EFFECTIVE;
    }

    public boolean isCompleted() {
        return this.factory != null
               && this.items != null && !this.items.isEmpty()
               && this.companyProfile != null
               && (this.clause != null || (this.clauseContent != null && !this.clauseContent.isBlank()));
    }

    public void revoke() {
        AssertionUtils.must(this.status == ProductionContractStatus.EFFECTIVE, INVALID_STATUS);
        this.status = ProductionContractStatus.REVOKED;
    }

    public boolean canDelete() {
        return this.status == ProductionContractStatus.DRAFT || this.status == ProductionContractStatus.REVOKED;
    }

    public void tidy() {
        if (this.items == null || this.items.isEmpty()) {
            this.productAmount = BigDecimal.ZERO;
            this.extraAmount = BigDecimal.ZERO;
            this.amount = ProductionContractAmount.empty();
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

        this.amount = ProductionContractAmount.create(this.productAmount.add(this.extraAmount), this.taxRate);

        this.totalQuantity = this.items.stream()
            .map(ProductionContractItem::getQuantity)
            .filter(Objects::nonNull)
            .mapToInt(Integer::intValue)
            .sum();
    }

    public void addItemsFromSchedules(List<ProductionSchedule> schedules) {
        AssertionUtils.must(this.status == ProductionContractStatus.DRAFT || this.status == ProductionContractStatus.REVOKED, INVALID_STATUS);
        var existingScheduleIds = this.items.stream()
            .map(ProductionContractItem::getScheduleId)
            .collect(Collectors.toSet());

        var newItems = new ArrayList<ProductionContractItem>();
        for (ProductionSchedule schedule : schedules) {
            if (existingScheduleIds.contains(schedule.getId())) {
                continue;
            }
            AssertionUtils.must(Objects.equals(schedule.getFactory().getId(), this.factory.getId()), INVALID_STATUS);
            AssertionUtils.must(Objects.isNull(schedule.getCurrency()) || Objects.equals(schedule.getCurrency(), this.paymentCurrency), CURRENCY_MISMATCH);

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
        AssertionUtils.must(this.status == ProductionContractStatus.DRAFT || this.status == ProductionContractStatus.REVOKED, INVALID_STATUS);
        this.items.stream()
            .filter(i -> Objects.equals(i.getId(), itemId))
            .findFirst()
            .ifPresent(i -> {
                this.items.remove(i);
                this.tidy();
            });

    }

}
