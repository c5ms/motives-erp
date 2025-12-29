package com.motiveschina.erp.domain.purchase;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.domain.common.clause.Clause;
import com.motiveschina.erp.domain.common.company.CompanyProfile;
import com.motiveschina.erp.domain.common.file.SysFile;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.common.partner.Supplier;
import com.motiveschina.erp.domain.plan.material.MaterialSchedule;
import com.motiveschina.erp.domain.plan.material.MaterialScheduleItem;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Entity
@Table(name = "purchase_contract")
@Getter
@Setter
@FieldNameConstants
public class PurchaseContract extends AbstractDomainRoot {

    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "采购合同状态无效");
    public static final ErrorCode PURCHASE_CONTRACT_NOT_EXIST = SimpleErrorCode.of("PURCHASE_CONTRACT_NOT_EXIST", "采购合同不存在");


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
     * 自定义合同编号
     */
    @Column(name = "custom_contract_no", length = 50)
    private String customContractNo;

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
     * 采购方式
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "purchase_type", nullable = false, length = 20)
    private PurchaseType purchaseType;

    /**
     * 采购目的
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "purpose", nullable = false, length = 20)
    private PurchasePurpose purpose;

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
    private PurchaseContractFee amount = PurchaseContractFee.empty();

    @Column(name = "extra_fee_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal extraFeeAmount = BigDecimal.ZERO;

    @OneToMany(mappedBy = "purchaseContract", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PurchaseContractItem> items = new ArrayList<>();

    @OneToMany(mappedBy = "purchaseContract", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PurchaseContractSummary> summaries = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "settlement_status", nullable = false, length = 20)
    private PurchaseContractSettlementStatus settlementStatus = PurchaseContractSettlementStatus.PENDING;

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
            this.amount = PurchaseContractFee.empty();
            this.extraFeeAmount = BigDecimal.ZERO;
            return;
        }
        BigDecimal totalAmountWithTax = BigDecimal.ZERO;
        BigDecimal extraAmount = BigDecimal.ZERO;
        for (PurchaseContractItem item : this.items) {
            item.calculateFee(this.taxRate);

            if (item.getAmount() != null && item.getAmount().getTotalAmountWithTax() != null) {
                totalAmountWithTax = totalAmountWithTax.add(item.getAmount().getTotalAmountWithTax());
            }
            if (item.getExtraFeeAmount() != null) {
                extraAmount = extraAmount.add(item.getExtraFeeAmount());
            }

        }
        this.extraFeeAmount = extraAmount;
        this.amount.calculateFromTotalAmountWithTax(totalAmountWithTax, this.taxRate);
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
            AssertionUtils.must(this.customer != null && schedule.getPlan() != null
                                && schedule.getPlan().getCustomer() != null
                                && Objects.equals(schedule.getPlan().getCustomer().getId(), this.customer.getId()),
                INVALID_STATUS.message("物料计划的客户必须与采购合同的客户一致"));

            var contractItem = new PurchaseContractItem();
            contractItem.setPurchaseContract(this);
            contractItem.setScheduleId(schedule.getId());
            contractItem.setBulkOrderId(schedule.getBulkOrderId());
            contractItem.setSupplier(schedule.getSupplier());
            contractItem.setSupplierMaterial(schedule.getSupplierMaterial());
            contractItem.setBulkOrderId(schedule.getBulkOrderId());
            contractItem.setBulkMaterialId(schedule.getBulkMaterialId());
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
                    // todo 这里使用了平均单价 不对吧？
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

}

