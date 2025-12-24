package com.motiveschina.erp.domain.purchasev2;

import com.motiveschina.erp.domain.common.clause.Clause;
import com.motiveschina.erp.domain.common.company.CompanyProfile;
import com.motiveschina.erp.domain.common.file.SysFile;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.common.partner.Supplier;
import com.motiveschina.erp.domain.plan.materialv2.MaterialScheduleItem;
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

import com.motiveschina.erp.domain.plan.materialv2.MaterialSchedule;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Entity
@Table(name = "purchase_contract")
@Getter
@Setter
@FieldNameConstants
public class PurchaseContract extends AbstractDomainRoot {

    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "采购合同状态无效");


    @Convert(converter = NoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private No no;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contract_file_id")
    private SysFile contractFile;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_profile_id")
    private CompanyProfile companyProfile;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "clause_id")
    private Clause clause;

    @Lob
    @Column(name = "clause_content", columnDefinition = "text")
    private String clauseContent;

    @Column(name = "signing_place", length = 50)
    private String signingPlace;

    @Column(name = "custom_contract_no", length = 50)
    private String customContractNo;

    @Column(name = "payment_method", length = 50)
    private String paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(name = "material_category", length = 20)
    private MaterialCategory materialCategory;

    @Embedded
    private PurchaseFee purchaseFee = PurchaseFee.empty();

    @OneToMany(mappedBy = "purchaseContract", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PurchaseContractItem> items = new ArrayList<>();

    @OneToMany(mappedBy = "purchaseContract", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PurchaseContractSummary> summaries = new ArrayList<>();

    @OneToMany(mappedBy = "purchaseContract", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PurchaseOtherFee> otherFees = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private PurchaseContractStatus status = PurchaseContractStatus.DRAFT;

    public void submit() {
        AssertionUtils.must(this.status == PurchaseContractStatus.DRAFT || this.status == PurchaseContractStatus.REVOKED, INVALID_STATUS);
        AssertionUtils.must(isCompleted(), INVALID_STATUS.message("合同信息不完整"));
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
        if (this.items == null || this.items.isEmpty()) {
            this.purchaseFee = PurchaseFee.empty();
            return;
        }
        BigDecimal totalAmountWithTax = BigDecimal.ZERO;
        for (PurchaseContractItem item : this.items) {
            item.calculateFee(this.taxRate);
            if (item.getPurchaseFee() != null && item.getPurchaseFee().getTotalAmountWithTax() != null) {
                totalAmountWithTax = totalAmountWithTax.add(item.getPurchaseFee().getTotalAmountWithTax());
            }
        }
        BigDecimal otherFeesTotal = this.otherFees != null ? this.otherFees.stream()
            .map(PurchaseOtherFee::getOtherFee)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add) : BigDecimal.ZERO;
        totalAmountWithTax = totalAmountWithTax.add(otherFeesTotal);
        this.purchaseFee.calculateFromTotalAmountWithTax(totalAmountWithTax, this.taxRate);
    }

    public void addItemsFromSchedules(List<MaterialSchedule> schedules) {
        AssertionUtils.must(this.status == PurchaseContractStatus.DRAFT || this.status == PurchaseContractStatus.REVOKED, INVALID_STATUS);
        var existingScheduleIds = this.items.stream()
            .map(PurchaseContractItem::getScheduleId)
            .collect(Collectors.toSet());

        var newItems = new ArrayList<PurchaseContractItem>();
        for (MaterialSchedule schedule : schedules) {
            if (existingScheduleIds.contains(schedule.getId())) {
                continue;
            }
            AssertionUtils.must(Objects.equals(schedule.getSupplier().getId(), this.supplier.getId()), INVALID_STATUS);

            var contractItem = new PurchaseContractItem();
            contractItem.setPurchaseContract(this);
            contractItem.setScheduleId(schedule.getId());
            contractItem.setSalesOrderId(schedule.getSalesOrderId());
            if (schedule.getItemLevel() && schedule.getItems() != null && !schedule.getItems().isEmpty()) {
                BigDecimal totalQty = schedule.getItems().stream()
                    .map(MaterialScheduleItem::getQuantity)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                contractItem.setQuantity(totalQty);
                BigDecimal totalAmount = schedule.getItems().stream()
                    .filter(scheduleItem -> scheduleItem.getUnitPrice() != null && scheduleItem.getQuantity() != null)
                    .map(scheduleItem -> scheduleItem.getUnitPrice().multiply(scheduleItem.getQuantity()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                if (totalQty.compareTo(BigDecimal.ZERO) > 0) {
                    contractItem.setPrice(totalAmount.divide(totalQty, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP));
                }
            } else {
                contractItem.setQuantity(schedule.getQuantity());
                contractItem.setPrice(schedule.getUnitPrice());
            }
            contractItem.calculateFee(this.taxRate);
            newItems.add(contractItem);
        }

        this.items.addAll(newItems);
        this.tidy();
    }

    public void removeItem(Long itemId) {
        AssertionUtils.must(this.status == PurchaseContractStatus.DRAFT || this.status == PurchaseContractStatus.REVOKED, INVALID_STATUS);
        this.items.stream()
            .filter(i -> Objects.equals(i.getId(), itemId))
            .findFirst()
            .ifPresent(i -> {
                this.items.remove(i);
                this.tidy();
            });
    }
}

