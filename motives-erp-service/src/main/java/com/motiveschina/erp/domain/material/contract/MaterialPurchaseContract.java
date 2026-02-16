package com.motiveschina.erp.domain.material.contract;

import com.motiveschina.erp.domain.sys.clause.Clause;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.file.SysFile;
import com.motiveschina.erp.domain.sys.material.MaterialCategory;
import com.motiveschina.erp.domain.sys.material.MaterialSource;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchase;
import com.motiveschina.erp.domain.material.request.MaterialRequestPurpose;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.model.SettlementStatus;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.shared.no.OrderNoJpaConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import org.hibernate.annotations.Type;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.apache.commons.lang3.Strings;
import org.jetbrains.annotations.NotNull;
import org.springframework.lang.NonNull;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Entity
@Table(name = "material_purchase_contract")
@Getter
@Setter
@NamedEntityGraph(name = MaterialPurchaseContract.GRAPH_WITH_ITEMS, attributeNodes = {
    @NamedAttributeNode("customer"),
    @NamedAttributeNode("supplier"),
    @NamedAttributeNode("contractFile"),
    @NamedAttributeNode("company"),
    @NamedAttributeNode("clause")
})
@FieldNameConstants
public class MaterialPurchaseContract extends AbstractDomainRoot {
    public static final String GRAPH_WITH_ITEMS = "MaterialPurchaseContract.withItems";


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

    @Column(name = "payment_method", length = 50)
    private String paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(name = "material_category", length = 20)
    private MaterialCategory materialCategory;

    @Enumerated(EnumType.STRING)
    @Column(name = "material_source", length = 20)
    private MaterialSource materialSource;

    @Enumerated(EnumType.STRING)
    @Column(name = "purpose", length = 20)
    private MaterialRequestPurpose purpose;

    @Column(name = "contract_term", length = 50)
    private String contractTerm;

    @Column(name = "incoterms", length = 50)
    private String incoterms;

    @Column(name = "light_source", length = 50)
    private String lightSource;

    @Embedded
    @NonNull
    private MaterialPurchaseAmount amount = MaterialPurchaseAmount.empty();

    @Column(name = "extra_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal extraAmount = BigDecimal.ZERO;

    @Column(name = "purchase_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal purchaseAmount = BigDecimal.ZERO;

    @OneToMany(mappedBy = "contract", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialPurchaseContractItem> items = new ArrayList<>();

    @OneToMany(mappedBy = "contract", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialPurchaseContractEntry> entries = new ArrayList<>();

    @OneToMany(mappedBy = "contract", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialPurchaseContractSummary> summaries = new ArrayList<>();

    @Type(JsonType.class)
    @Column(name = "receivers", columnDefinition = "json")
    private List<MaterialPurchaseReceiver> receivers = new ArrayList<>();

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
        return this.company != null && (this.clause != null || (this.clauseContent != null && !this.clauseContent.isBlank()));
    }

    public void revoke() {
        this.status = MaterialPurchaseContractStatus.REVOKED;
    }

    public boolean canDelete() {
        return this.status == MaterialPurchaseContractStatus.DRAFT || this.status == MaterialPurchaseContractStatus.REVOKED;
    }

    public void tidy() {
        for (MaterialPurchaseContractItem item : this.items) {
            item.tidy();
        }

        this.purchaseAmount = this.items
            .stream()
            .map(MaterialPurchaseContractItem::getPurchaseAmount)
            .reduce(BigDecimal::add)
            .orElse(BigDecimal.ZERO);

        this.extraAmount = this.items
            .stream()
            .map(MaterialPurchaseContractItem::getExtraAmount)
            .reduce(BigDecimal::add)
            .orElse(BigDecimal.ZERO);

        this.amount = MaterialPurchaseAmount.create(this.purchaseAmount.add(this.extraAmount), this.taxRate);

    }

    public boolean isMatch(MaterialPurchase purchase) {
        return this.supplier.hasTheSameId(purchase.getSupplier())
               && this.customer.hasTheSameId(purchase.getCustomer())
               && this.purpose == purchase.getPurpose()
               && Strings.CS.equals(this.currency, purchase.getCurrency())
               && this.materialCategory == purchase.getMaterial().getCategory()
               && this.materialSource == purchase.getMaterial().getSource();
    }

    public void addItems(List<MaterialPurchase> purchases) {
        var existingPurchaseIds = this.items.stream()
            .map(MaterialPurchaseContractItem::getPurchaseId)
            .collect(Collectors.toSet());

        var newItems = new ArrayList<MaterialPurchaseContractItem>();
        for (MaterialPurchase purchase : purchases) {
            if (existingPurchaseIds.contains(purchase.getId())) {
                continue;
            }
            var contractItem = createItem(purchase);
            newItems.add(contractItem);
        }

        this.items.addAll(newItems);
        this.tidy();
    }

    @NotNull
    private MaterialPurchaseContractItem createItem(MaterialPurchase purchase) {
        var contractItem = new MaterialPurchaseContractItem();
        contractItem.setContract(this);
        contractItem.setPurchaseId(purchase.getId());
        contractItem.setSupplier(purchase.getSupplier());
        contractItem.setMaterial(purchase.getMaterial());
        contractItem.setBulkOrderId(purchase.getBulkOrderId());
        contractItem.setBulkMaterialId(purchase.getBulkMaterialId());
        contractItem.setPurchaseAmount(purchase.getTotalAmount());
        contractItem.setPurchaseOrderId(purchase.getPurchaseOrderId());
        contractItem.setCustomer(purchase.getCustomer());
        contractItem.setReceiver(purchase.getReceiveFactory());
        contractItem.setUnitPrice(purchase.getUnitPrice());
        contractItem.setQuantity(purchase.getScheduleQty());
        contractItem.tidy();
        return contractItem;
    }

    public Optional<MaterialPurchaseContractItem> removeItem(Long itemId) {
        var removed = this.items.stream()
            .filter(i -> Objects.equals(i.getId(), itemId))
            .findFirst();

        removed.ifPresent(i -> {
            this.items.remove(i);
            this.tidy();
        });
        return removed;
    }

    public Optional<MaterialPurchaseContractItem> getItem(Long purchaseContractItemId) {
        return this.items.stream()
            .filter(i -> i.hasTheSameId(purchaseContractItemId))
            .findFirst();
    }

    public MaterialPurchaseContract setEntries(List<MaterialPurchaseContractEntry> entries) {
        this.entries.clear();
        this.entries.addAll(entries);
        return this;
    }

    public MaterialPurchaseContract setSummaries(List<MaterialPurchaseContractSummary> summaries) {
        this.summaries.clear();
        this.summaries.addAll(summaries);
        return this;
    }

}

