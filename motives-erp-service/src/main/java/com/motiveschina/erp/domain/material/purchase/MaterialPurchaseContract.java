package com.motiveschina.erp.domain.material.purchase;

import cn.hutool.core.util.StrUtil;
import com.motiveschina.erp.domain.material.request.MaterialRequestPurpose;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.model.ContractAmount;
import com.motiveschina.erp.domain.shared.model.SettlementStatus;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.shared.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.clause.Clause;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.file.SysFile;
import com.motiveschina.erp.domain.sys.material.MaterialCategory;
import com.motiveschina.erp.domain.sys.material.MaterialSource;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.hibernate.annotations.Type;
import org.springframework.lang.NonNull;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "material_purchase_contract")
@Getter
@Setter
@FieldNameConstants
public class MaterialPurchaseContract extends AbstractDomainRoot {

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

    @Enumerated(EnumType.STRING)
    @Column(name = "material_category", length = 20)
    private MaterialCategory materialCategory;

    @Enumerated(EnumType.STRING)
    @Column(name = "material_source", length = 20)
    private MaterialSource materialSource;

    @Enumerated(EnumType.STRING)
    @Column(name = "purpose", length = 20)
    private MaterialRequestPurpose purpose;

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

    @OneToMany(mappedBy = "contract", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialPurchaseContractEntry> entries = new ArrayList<>();

    @Type(JsonType.class)
    @Column(name = "receivers", columnDefinition = "json")
    private List<MaterialPurchaseContractReceiver> receivers = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "settlement_status", length = 20)
    private SettlementStatus settlementStatus = SettlementStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private MaterialPurchaseContractStatus status = MaterialPurchaseContractStatus.DRAFT;

    public void review() {
        this.status = MaterialPurchaseContractStatus.REVIEW;
    }

    public void refuse() {
        this.status = MaterialPurchaseContractStatus.REFUSE;
    }

    public void submit() {
        this.status = MaterialPurchaseContractStatus.EFFECTIVE;
    }

    public boolean isCompleted() {
        return this.company != null
            && (this.clause != null || (this.clauseContent != null && !this.clauseContent.isBlank()));
    }

    public void revoke() {
        this.status = MaterialPurchaseContractStatus.REVOKED;
    }

    public boolean canDelete() {
        return this.status == MaterialPurchaseContractStatus.DRAFT
            || this.status == MaterialPurchaseContractStatus.REVOKED;
    }

    public void sync(List<MaterialPurchaseSchedule> purchaseSchedules) {
        for (MaterialPurchaseSchedule purchaseSchedule : purchaseSchedules) {
            this.entries.stream()
                .filter(e -> e.isMatch(purchaseSchedule))
                .findFirst()
                .ifPresent(entry -> entry.merge(purchaseSchedule));
        }
    }

    /**
     * 根据采购计划，生成合同明细
     *
     * @param purchaseSchedules 要签订到该合同的采购计划
     */
    public void signup(List<MaterialPurchaseSchedule> purchaseSchedules) {
        for (MaterialPurchaseSchedule purchaseSchedule : purchaseSchedules) {
            purchaseSchedule.setContract(this);
        }

        // 汇总合同采购条目
        this.entries.clear();
        for (MaterialPurchaseSchedule purchaseSchedule : purchaseSchedules) {
            var entry = this.entries.stream()
                .filter(e -> e.isMatch(purchaseSchedule))
                .findFirst()
                .orElseGet(() -> {
                    var newEntry = MaterialPurchaseContractEntry.create(this, purchaseSchedule);
                    this.entries.add(newEntry);
                    return newEntry;
                });
            entry.merge(purchaseSchedule);
            entry.tidy();
        }

        // 汇总合同接收方
        var existingReceivers = this.receivers.stream().map(MaterialPurchaseContractReceiver::getFactoryId).toList();
        var currentReceivers = purchaseSchedules.stream()
            .map(MaterialPurchaseSchedule::getReceiveFactory)
            .filter(Objects::nonNull)
            .map(AbstractDomainRoot::getId)
            .toList();
        this.receivers.removeIf(r -> !currentReceivers.contains(r.getFactoryId()));
        purchaseSchedules.stream()
            .map(MaterialPurchaseSchedule::getReceiveFactory)
            .filter(Objects::nonNull)
            .filter(r -> !existingReceivers.contains(r.getId()))
            .map(MaterialPurchaseContractReceiver::create)
            .forEach(r -> this.receivers.add(r));

        // 汇总合同金额
        var totalAmountWithTax = this.entries.stream()
            .map(MaterialPurchaseContractEntry::getContractAmount)
            .map(ContractAmount::getTotalAmountWithTax)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.amount = ContractAmount.create(totalAmountWithTax, this.taxRate);
    }

    public boolean isMatch(MaterialPurchaseSchedule purchaseSchedule) {
        return this.supplier.hasTheSameId(purchaseSchedule.getSupplier())
            && this.customer.hasTheSameId(purchaseSchedule.getCustomer())
            && this.purpose == purchaseSchedule.getPurpose()
            && StrUtil.equalsIgnoreCase(this.currency, purchaseSchedule.getCurrency())
            && this.materialCategory == purchaseSchedule.getMaterial().getCategory()
            && this.materialSource == purchaseSchedule.getMaterial().getSource();
    }

}
