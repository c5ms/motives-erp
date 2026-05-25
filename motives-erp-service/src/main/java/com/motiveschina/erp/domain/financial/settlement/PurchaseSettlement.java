package com.motiveschina.erp.domain.financial.settlement;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.financial.payment.PaymentRequest;
import com.motiveschina.erp.domain.material.receive.MaterialReceipt;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrder;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrderFee;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import com.motiveschina.erp.framework.utils.AmountUtil;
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
@Table(name = "purchase_settlement")
@Getter
@Setter
@FieldNameConstants
public class PurchaseSettlement extends AbstractDomainRoot {

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_order_id")
    private PurchaseOrder purchaseOrder;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private PurchaseSettlementStatus status = PurchaseSettlementStatus.DRAFT;

    @Column(name = "total_settled_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalSettledAmount;

    @Column(name = "total_contract_fee_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalContractFeeAmount;

    @Column(name = "total_settlement_fee_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalSettlementFeeAmount;

    @Column(name = "total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount;

    @ElementCollection
    @CollectionTable(name = "purchase_settlement_contract_fee", joinColumns = @JoinColumn(name = "settlement_id"))
    @Column(name = "contract_fee_id")
    private List<Long> contractFeeIds = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "purchase_settlement_other_fee", joinColumns = @JoinColumn(name = "settlement_id"))
    @Column(name = "other_fee_id")
    private List<Long> otherFeeIds = new ArrayList<>();

    @Column(name = "total_other_fee_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalOtherFeeAmount;

    @Column(name = "paid_other_fee_offset_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal paidOtherFeeOffsetAmount;

    @OneToMany(mappedBy = "purchaseSettlement", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PurchaseSettlementFee> settlementFees = new ArrayList<>();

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

    public static PurchaseSettlement create(PurchaseOrder purchaseOrder) {
        var settlement = new PurchaseSettlement();
        settlement.setPurchaseOrder(purchaseOrder);
        settlement.setSupplier(purchaseOrder.getSupplier());
        return settlement;
    }

    public void calculateTotalAmount(List<MaterialReceipt> receipts, List<PurchaseOrderFee> contractFees) {
        BigDecimal itemsAmount = BigDecimal.ZERO;
        if (CollUtil.isNotEmpty(receipts)) {
            // 公式：收料条目结算金额 = settledAmount + totalFeeAmount + allocatedFeeAmount
            for (var receipt : receipts) {
                if (CollUtil.isNotEmpty(receipt.getItems())) {
                    itemsAmount = itemsAmount.add(receipt.getItems().stream()
                        .map(item -> AmountUtil.roundMoney(NumberUtil.add(item.getSettledAmount(), item.getTotalFeeAmount(), item.getAllocatedFeeAmount())))
                        .filter(Objects::nonNull)
                        .reduce(BigDecimal.ZERO, BigDecimal::add));
                }
            }
        }

        BigDecimal contractFeeAmount = BigDecimal.ZERO;
        if (CollUtil.isNotEmpty(this.contractFeeIds) && CollUtil.isNotEmpty(contractFees)) {
            contractFeeAmount = contractFees.stream()
                .filter(f -> this.contractFeeIds.contains(f.getId()))
                .map(PurchaseOrderFee::getAmount)
                .filter(Objects::nonNull)
                .map(AmountUtil::roundMoney)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        BigDecimal settlementFeeAmount = BigDecimal.ZERO;
        if (CollUtil.isNotEmpty(this.settlementFees)) {
            settlementFeeAmount = this.settlementFees.stream()
                .map(PurchaseSettlementFee::getAmount)
                .filter(Objects::nonNull)
                .map(AmountUtil::roundMoney)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        this.totalSettledAmount = itemsAmount;
        this.totalContractFeeAmount = contractFeeAmount;
        this.totalSettlementFeeAmount = settlementFeeAmount;
        this.totalAmount = NumberUtil.add(itemsAmount, contractFeeAmount, settlementFeeAmount);
    }

    public void addSettlementFee(PurchaseSettlementFee fee) {
        fee.setPurchaseSettlement(this);
        this.settlementFees.add(fee);
    }

    public void removeSettlementFee(Long feeId) {
        this.settlementFees.removeIf(fee -> fee.hasTheSameId(feeId));
    }

    public void removeItemFees(Long itemId) {
        this.settlementFees.removeIf(fee -> fee.getMaterialBatch() != null && fee.getMaterialBatch().hasTheSameId(itemId));
    }

    public void attachToPaymentRequest(PaymentRequest paymentRequest) {
        AssertionUtils.must(this.status == PurchaseSettlementStatus.EFFECTIVE, "结算单状态不正确");
        AssertionUtils.must(!Boolean.TRUE.equals(this.isPaid), "结算单已付款");
        AssertionUtils.must(this.paymentRequest == null, "结算单已关联其他付款申请");
        AssertionUtils.must(this.supplier != null
            && this.supplier.getId().equals(paymentRequest.getSupplier().getId()), "收款方不一致");
        AssertionUtils.must(this.purchaseOrder != null && this.purchaseOrder.getCurrency() != null
            && this.purchaseOrder.getCurrency().equals(paymentRequest.getCurrency()), "币种不一致");
        this.paymentRequest = paymentRequest;
    }

    public void detachFromPaymentRequest(PaymentRequest paymentRequest) {
        AssertionUtils.must(this.paymentRequest != null
            && this.paymentRequest.getId().equals(paymentRequest.getId()), "结算单未关联该付款申请");
        AssertionUtils.must(!Boolean.TRUE.equals(this.isPaid), "结算单已付款，无法移除");
        this.paymentRequest = null;
    }

    public void markPaid() {
        AssertionUtils.must(this.status == PurchaseSettlementStatus.EFFECTIVE, "结算单状态不正确");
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
        return this.status == PurchaseSettlementStatus.DRAFT || this.status == PurchaseSettlementStatus.CANCELED;
    }
}
