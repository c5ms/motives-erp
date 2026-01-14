package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.domain.common.clause.Clause;
import com.motiveschina.erp.domain.common.company.CompanyProfile;
import com.motiveschina.erp.domain.common.file.SysFile;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.common.material.MaterialSource;
import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.common.partner.Supplier;
import com.motiveschina.erp.domain.plan.material.MaterialPlanPurpose;
import com.motiveschina.erp.domain.plan.material.MaterialSchedule;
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
import org.apache.commons.lang3.Strings;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Entity
@Table(name = "purchase_contract")
@Getter
@Setter
@NamedEntityGraph(name = PurchaseContract.GRAPH_WITH_ITEMS, attributeNodes = {
    @NamedAttributeNode("customer"),
    @NamedAttributeNode("supplier"),
    @NamedAttributeNode("contractFile"),
    @NamedAttributeNode("companyProfile"),
    @NamedAttributeNode("clause")
})
@FieldNameConstants
public class PurchaseContract extends AbstractDomainRoot {
    public static final String GRAPH_WITH_ITEMS="PurchaseContract.withItems";

    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "采购合同状态无效");
    public static final ErrorCode INVALID_INFO = SimpleErrorCode.of("INVALID_INFO", "合同信息不完整");
    public static final ErrorCode APPROVAL_STATUS = SimpleErrorCode.of("APPROVAL_STATUS", "当前状态不可提交审批");

    @Convert(converter = NoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private No no;

    /**
     * 供应商
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    /**
     * 客户
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    /**
     * 税率
     */
    @Column(name = "tax_rate", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal taxRate = BigDecimal.ZERO;

    /**
     * 币种
     */
    @Column(name = "currency", nullable = false, length = 50)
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
    @Column(name = "material_source", nullable = false, length = 20)
    private MaterialSource materialSource;

    /**
     * 采购目的
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "purpose", nullable = false, length = 20)
    private MaterialPlanPurpose purpose;

    /**
     * 合同账期
     */
    @Column(name = "contract_term", nullable = false, length = 50)
    private String contractTerm;

    /**
     * 价格条款
     */
    @Column(name = "incoterms", nullable = false, length = 50)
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
    private PurchaseContractAmount amount = PurchaseContractAmount.empty();

    @Column(name = "extra_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal extraAmount = BigDecimal.ZERO;

    @Column(name = "purchase_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal purchaseAmount = BigDecimal.ZERO;

    @OneToMany(mappedBy = "purchaseContract", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PurchaseContractItem> items = new ArrayList<>();

    @OneToMany(mappedBy = "purchaseContract", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PurchaseContractEntry> entries = new ArrayList<>();

    @OneToMany(mappedBy = "purchaseContract", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PurchaseContractReceiveFactory> receiveFactories = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "settlement_status", nullable = false, length = 20)
    private PurchaseContractSettlementStatus settlementStatus = PurchaseContractSettlementStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private PurchaseContractStatus status = PurchaseContractStatus.DRAFT;

    public void review() {
        AssertionUtils.must(this.status == PurchaseContractStatus.DRAFT || this.status == PurchaseContractStatus.REFUSE|| this.status == PurchaseContractStatus.REVOKED, APPROVAL_STATUS);
        AssertionUtils.must(isCompleted(), INVALID_INFO);
        this.status = PurchaseContractStatus.REVIEW;
    }
    public void refuse() {
        AssertionUtils.must(this.status == PurchaseContractStatus.REVIEW, INVALID_STATUS);
        this.status = PurchaseContractStatus.REFUSE;
    }

    public void submit() {
        AssertionUtils.must(this.status == PurchaseContractStatus.REVIEW, INVALID_STATUS);
        AssertionUtils.must(isCompleted(), INVALID_INFO);
        this.status = PurchaseContractStatus.EFFECTIVE;
    }

    public boolean isCompleted() {
        return this.companyProfile != null && (this.clause != null || (this.clauseContent != null && !this.clauseContent.isBlank()));
    }

    public void revoke() {
        AssertionUtils.must(this.status == PurchaseContractStatus.EFFECTIVE, INVALID_STATUS);
        this.status = PurchaseContractStatus.REVOKED;
    }

    public boolean canDelete() {
        return this.status == PurchaseContractStatus.DRAFT || this.status == PurchaseContractStatus.REVOKED;
    }

    public boolean canGenerate() {
        return isCompleted();
    }

    public void tidy() {
        for (PurchaseContractItem item : this.items) {
            item.tidy();
        }

        this.purchaseAmount = this.items
            .stream()
            .map(PurchaseContractItem::getPurchaseAmount)
            .reduce(BigDecimal::add)
            .orElse(BigDecimal.ZERO);

        this.extraAmount = this.items
            .stream()
            .map(PurchaseContractItem::getExtraAmount)
            .reduce(BigDecimal::add)
            .orElse(BigDecimal.ZERO);

        this.amount = PurchaseContractAmount.create(this.purchaseAmount.add(this.extraAmount), this.taxRate);

    }

    public boolean isMatch(MaterialSchedule schedule) {
        return this.supplier.hasTheSameId(schedule.getSupplier())
            && this.customer.hasTheSameId(schedule.getCustomer())
            && this.purpose == schedule.getPurpose()
            && Strings.CS.equals(this.currency, schedule.getCurrency())
            && this.materialCategory == schedule.getMaterial().getCategory()
            && this.materialSource == schedule.getMaterial().getSource();
    }

    public void addItemsFromSchedules(List<MaterialSchedule> schedules) {
        AssertionUtils.must(this.status == PurchaseContractStatus.DRAFT || this.status == PurchaseContractStatus.REVOKED, INVALID_STATUS);
        AssertionUtils.must(schedules.stream().allMatch(this::isMatch), INVALID_STATUS.message("合同信息不匹配"));

        var existingScheduleIds = this.items.stream()
            .map(PurchaseContractItem::getScheduleId)
            .collect(Collectors.toSet());

        var newItems = new ArrayList<PurchaseContractItem>();
        for (MaterialSchedule schedule : schedules) {
            if (existingScheduleIds.contains(schedule.getId())) {
                continue;
            }
            var contractItem = new PurchaseContractItem();
            contractItem.setPurchaseContract(this);
            contractItem.setScheduleId(schedule.getId());
            contractItem.setBulkOrderId(schedule.getBulkOrderId());
            contractItem.setSupplier(schedule.getSupplier());
            contractItem.setMaterial(schedule.getMaterial());
            contractItem.setBulkOrderId(schedule.getBulkOrderId());
            contractItem.setBulkMaterialId(schedule.getBulkMaterialId());
            contractItem.setPurchaseAmount(schedule.getTotalAmount());
            contractItem.tidy();
            newItems.add(contractItem);
        }

        this.items.addAll(newItems);
        this.tidy();
    }

    public Optional<PurchaseContractItem> removeItem(Long itemId) {
        AssertionUtils.must(this.status == PurchaseContractStatus.DRAFT || this.status == PurchaseContractStatus.REVOKED, INVALID_STATUS);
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
        this.settlementStatus = PurchaseContractSettlementStatus.COMPLETED;
    }

    public void pendingSettlement(long settleCount) {
        if (settleCount > 0) {
            this.settlementStatus = PurchaseContractSettlementStatus.IN_PROGRESS;
        } else {
            this.settlementStatus = PurchaseContractSettlementStatus.PENDING;
        }
    }

    public Optional<PurchaseContractItem> getItem(Long purchaseContractItemId) {
        return this.items.stream()
            .filter(i -> i.hasTheSameId(purchaseContractItemId))
            .findFirst();
    }

    public PurchaseContract setEntries(List<PurchaseContractEntry> entries) {
        this.entries.clear();
        this.entries.addAll(entries);
        return this;
    }

    public PurchaseContract setReceiveFactories(List<PurchaseContractReceiveFactory> receiveFactories) {
        this.receiveFactories.clear();
        this.receiveFactories.addAll(receiveFactories);
        return this;
    }
}

