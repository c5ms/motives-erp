package com.motiveschina.erp.domain.financial.settlement;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContract;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContractFee;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceipt;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItem;
import com.motiveschina.erp.domain.financial.payment.PaymentRequest;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.shared.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "material_purchase_settlement")
@Getter
@Setter
@FieldNameConstants
public class MaterialPurchaseSettlement extends AbstractDomainRoot {

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contract_id")
    private MaterialPurchaseContract contract;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private MaterialPurchaseSettlementStatus status = MaterialPurchaseSettlementStatus.DRAFT;

    @Column(name = "total_settled_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalSettledAmount;

    @Column(name = "total_contract_fee_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalContractFeeAmount;

    @Column(name = "total_settlement_fee_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalSettlementFeeAmount;

    @Column(name = "total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount;

    @ElementCollection
    @CollectionTable(name = "material_purchase_settlement_contract_fee", joinColumns = @JoinColumn(name = "settlement_id"))
    @Column(name = "contract_fee_id")
    private List<Long> contractFeeIds = new ArrayList<>();

    @OneToMany(mappedBy = "settlement", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialPurchaseSettlementFee> settlementFees = new ArrayList<>();

    @Column(name = "remark", length = 500)
    private String remark;

    @Column(name = "invoice_remark", length = 500)
    private String invoiceRemark;

    // 结算日期
    @Column(name = "settlement_date")
    private LocalDate settlementDate;

    // 结算人
    @Column(name = "settler", length = 50)
    private String settler;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_request_id")
    private PaymentRequest paymentRequest;

    @Column(name = "is_paid", columnDefinition = "boolean default false")
    private Boolean isPaid = false;

    public void calculateTotalAmount(List<MaterialPurchaseReceipt> receipts, List<MaterialPurchaseContractFee> contractFees) {
        BigDecimal itemsAmount = BigDecimal.ZERO;
        if (CollUtil.isNotEmpty(receipts)) {
            for (var receipt : receipts) {
                if (CollUtil.isNotEmpty(receipt.getItems())) {
                    itemsAmount = itemsAmount.add(receipt.getItems().stream()
                        .map(MaterialPurchaseReceiptItem::getSettledAmount)
                        .filter(Objects::nonNull)
                        .reduce(BigDecimal.ZERO, BigDecimal::add));
                }
            }
        }

        BigDecimal contractFeeAmount = BigDecimal.ZERO;
        if (CollUtil.isNotEmpty(this.contractFeeIds) && CollUtil.isNotEmpty(contractFees)) {
            contractFeeAmount = contractFees.stream()
                .filter(f -> this.contractFeeIds.contains(f.getId()))
                .map(MaterialPurchaseContractFee::getAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        BigDecimal settlementFeeAmount = BigDecimal.ZERO;
        if (CollUtil.isNotEmpty(this.settlementFees)) {
            settlementFeeAmount = this.settlementFees.stream()
                .map(MaterialPurchaseSettlementFee::getAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        this.totalSettledAmount = itemsAmount;
        this.totalContractFeeAmount = contractFeeAmount;
        this.totalSettlementFeeAmount = settlementFeeAmount;
        this.totalAmount = NumberUtil.add(itemsAmount, contractFeeAmount, settlementFeeAmount);
    }

    public void addSettlementFee(MaterialPurchaseSettlementFee fee) {
        fee.setSettlement(this);
        this.settlementFees.add(fee);
    }

    public void removeSettlementFee(Long feeId) {
        this.settlementFees.removeIf(fee -> fee.hasTheSameId(feeId));
    }

    public void removeItemFees(Long itemId) {
        this.settlementFees.removeIf(fee -> fee.getItem() != null && fee.getItem().hasTheSameId(itemId));
    }

    public static MaterialPurchaseSettlement create(MaterialPurchaseContract contract) {
        var settlement = new MaterialPurchaseSettlement();
        settlement.setContract(contract);
        settlement.setSupplier(contract.getSupplier());
        return settlement;
    }

    public void attachToPaymentRequest(PaymentRequest paymentRequest) {
        AssertionUtils.must(this.status == MaterialPurchaseSettlementStatus.EFFECTIVE, "结算单状态不正确");
        AssertionUtils.must(!Boolean.TRUE.equals(this.isPaid), "结算单已付款");
        AssertionUtils.must(this.paymentRequest == null, "结算单已关联其他付款申请");
        AssertionUtils.must(this.supplier != null
            && this.supplier.getId().equals(paymentRequest.getSupplier().getId()), "收款方不一致");
        AssertionUtils.must(this.contract != null && this.contract.getCurrency() != null
            && this.contract.getCurrency().equals(paymentRequest.getCurrency()), "币种不一致");
        this.paymentRequest = paymentRequest;
    }

    public void detachFromPaymentRequest(PaymentRequest paymentRequest) {
        AssertionUtils.must(this.paymentRequest != null
            && this.paymentRequest.getId().equals(paymentRequest.getId()), "结算单未关联该付款申请");
        AssertionUtils.must(!Boolean.TRUE.equals(this.isPaid), "结算单已付款，无法移除");
        this.paymentRequest = null;
    }

    public void markPaid() {
        AssertionUtils.must(this.status == MaterialPurchaseSettlementStatus.EFFECTIVE, "结算单状态不正确");
        AssertionUtils.must(!Boolean.TRUE.equals(this.isPaid), "结算单已付款");
        AssertionUtils.must(this.paymentRequest != null, "结算单未关联付款申请");
        this.isPaid = true;
    }

    public void revokePayment() {
        AssertionUtils.must(Boolean.TRUE.equals(this.isPaid), "结算单未付款");
        this.paymentRequest = null;
        this.isPaid = false;
    }

    public boolean canEdit() {
        return this.status == MaterialPurchaseSettlementStatus.DRAFT
            || this.status == MaterialPurchaseSettlementStatus.CANCELED;
    }
}
