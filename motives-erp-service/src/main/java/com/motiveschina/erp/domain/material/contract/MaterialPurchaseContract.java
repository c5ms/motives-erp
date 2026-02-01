package com.motiveschina.erp.domain.material.contract;

import com.motiveschina.erp.domain.common.clause.Clause;
import com.motiveschina.erp.domain.common.company.CompanyProfile;
import com.motiveschina.erp.domain.common.file.SysFile;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.common.material.MaterialSource;
import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.common.partner.Supplier;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchase;
import com.motiveschina.erp.domain.material.request.MaterialRequestPurpose;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.domain.shared.no.NoJpaConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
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
    @NamedAttributeNode("companyProfile"),
    @NamedAttributeNode("clause")
})
@FieldNameConstants
public class MaterialPurchaseContract extends AbstractDomainRoot {
    public static final String GRAPH_WITH_ITEMS = "MaterialPurchaseContract.withItems";


    @Convert(converter = NoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private No no;

    /**
     * 供应商
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    /**
     * 客户
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    /**
     * 税率
     */
    @Column(name = "tax_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal taxRate = BigDecimal.ZERO;

    /**
     * 币种
     */
    @Column(name = "currency", length = 50)
    private String currency;

    /**
     * 合同文件
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contract_file_id")
    private SysFile contractFile;

    /**
     * 公司抬头
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_profile_id")
    private CompanyProfile companyProfile;

    /**
     * 合同条款
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "clause_id")
    private Clause clause;

    /**
     * 合同条款内容
     */
    @Lob
    @Column(name = "clause_content", columnDefinition = "text")
    private String clauseContent;

    /**
     * 签单地点
     */
    @Column(name = "signing_place", length = 50)
    private String signingPlace;

    /**
     * 付款方式
     */
    @Column(name = "payment_method", length = 50)
    private String paymentMethod;

    /**
     * 采购类别
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "material_category", length = 20)
    private MaterialCategory materialCategory;

    /**
     * 物料类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "material_source", length = 20)
    private MaterialSource materialSource;

    /**
     * 采购目的
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "purpose", length = 20)
    private MaterialRequestPurpose purpose;

    /**
     * 合同账期
     */
    @Column(name = "contract_term", length = 50)
    private String contractTerm;

    /**
     * 价格条款
     */
    @Column(name = "incoterms", length = 50)
    private String incoterms;

    /**
     * 对色光源
     */
    @Column(name = "light_source", length = 50)
    private String lightSource;

    /**
     * 合同费用
     */
    @Embedded
    @NonNull
    private MaterialPurchaseContractAmount amount = MaterialPurchaseContractAmount.empty();

    @Column(name = "extra_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal extraAmount = BigDecimal.ZERO;

    @Column(name = "purchase_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal purchaseAmount = BigDecimal.ZERO;

    @OneToMany(mappedBy = "materialPurchaseContract", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialPurchaseContractItem> items = new ArrayList<>();

    @OneToMany(mappedBy = "materialPurchaseContract", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialPurchaseContractEntry> entries = new ArrayList<>();

    @OneToMany(mappedBy = "materialPurchaseContract", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialPurchaseContractReceiveFactory> receiveFactories = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "settlement_status", length = 20)
    private MaterialPurchaseContractSettlementStatus settlementStatus = MaterialPurchaseContractSettlementStatus.PENDING;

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
        return this.companyProfile != null && (this.clause != null || (this.clauseContent != null && !this.clauseContent.isBlank()));
    }

    public void revoke() {
        this.status = MaterialPurchaseContractStatus.REVOKED;
    }

    public boolean canDelete() {
        return this.status == MaterialPurchaseContractStatus.DRAFT || this.status == MaterialPurchaseContractStatus.REVOKED;
    }

    public boolean canGenerate() {
        return isCompleted();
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

        this.amount = MaterialPurchaseContractAmount.create(this.purchaseAmount.add(this.extraAmount), this.taxRate);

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
            var contractItem = getPurchaseContractItem(purchase);
            newItems.add(contractItem);
        }

        this.items.addAll(newItems);
        this.tidy();
    }

    @NotNull
    private MaterialPurchaseContractItem getPurchaseContractItem(MaterialPurchase purchase) {
        var contractItem = new MaterialPurchaseContractItem();
        contractItem.setMaterialPurchaseContract(this);
        contractItem.setPurchaseId(purchase.getId());
        contractItem.setBulkOrderId(purchase.getBulkOrderId());
        contractItem.setSupplier(purchase.getSupplier());
        contractItem.setMaterial(purchase.getMaterial());
        contractItem.setBulkOrderId(purchase.getBulkOrderId());
        contractItem.setBulkMaterialId(purchase.getBulkMaterialId());
        contractItem.setPurchaseAmount(purchase.getTotalAmount());
        contractItem.setPreparationId(purchase.getPreparationId());
        contractItem.setCustomer(purchase.getCustomer());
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

    public void completeSettlement() {
        this.settlementStatus = MaterialPurchaseContractSettlementStatus.COMPLETED;
    }

    public void pendingSettlement(long settleCount) {
        if (settleCount > 0) {
            this.settlementStatus = MaterialPurchaseContractSettlementStatus.IN_PROGRESS;
        } else {
            this.settlementStatus = MaterialPurchaseContractSettlementStatus.PENDING;
        }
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

    public MaterialPurchaseContract setReceiveFactories(List<MaterialPurchaseContractReceiveFactory> receiveFactories) {
        this.receiveFactories.clear();
        this.receiveFactories.addAll(receiveFactories);
        return this;
    }
}

