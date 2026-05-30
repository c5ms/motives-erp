package com.motiveschina.erp.domain.financial.tariff;

import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.financial.payment.PaymentRequest;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Forwarder;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AmountUtil;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tariff_settlement")
@Getter
@Setter
@FieldNameConstants
public class TariffSettlement extends AbstractDomainRoot {

    @Convert(converter = com.motiveschina.erp.domain.core.no.OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private com.motiveschina.erp.domain.core.no.OrderNo no;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(name = "currency", length = 20)
    private String currency;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payee_id")
    private Forwarder payee;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private TariffSettlementStatus status = TariffSettlementStatus.DRAFT;

    @Column(name = "settlement_date")
    private LocalDate settlementDate;

    @Column(name = "settler", length = 50)
    private String settler;

    @Column(name = "shipment_count")
    private Integer shipmentCount = 0;

    @Column(name = "total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount;

    @Column(name = "total_fee_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalFeeAmount = BigDecimal.ZERO;

    @Column(name = "remark", length = 500)
    private String remark;

    @OneToMany(mappedBy = "tariffSettlement", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TariffSettlementFee> fees = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_request_id")
    private PaymentRequest paymentRequest;

    @Column(name = "is_paid", columnDefinition = "boolean default false")
    private Boolean isPaid = false;

    public static TariffSettlement create(Customer customer, String currency, Company company, Forwarder payee) {
        var settlement = new TariffSettlement();
        settlement.setCustomer(customer);
        settlement.setCurrency(currency);
        settlement.setCompany(company);
        settlement.setPayee(payee);
        settlement.setStatus(TariffSettlementStatus.DRAFT);
        settlement.setShipmentCount(0);
        return settlement;
    }

    // 规则：只有草稿状态可编辑
    public boolean canEdit() {
        return this.status == TariffSettlementStatus.DRAFT;
    }

    public void addFee(TariffSettlementFee fee) {
        fee.setTariffSettlement(this);
        this.fees.add(fee);
    }

    public void removeFee(Long feeId) {
        this.fees.removeIf(fee -> fee.hasTheSameId(feeId));
    }

    public void removeShipmentFees(Long shipmentId) {
        this.fees.removeIf(fee -> fee.getShipment() != null && fee.getShipment().hasTheSameId(shipmentId));
    }

    // 公式：总金额 = Σ(出货单实际税金) + Σ(费用明细)
    // 规则：金额先舍入到2位，结果保留2位
    public void calculateTotalAmount(List<BulkShipment> shipments) {
        BigDecimal shipmentAmount = shipments.stream()
            .filter(s -> s.getTariffSettlementAmount() != null)
            .map(BulkShipment::getTariffSettlementAmount)
            .map(AmountUtil::roundMoney)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal feeAmount = this.fees.stream()
            .filter(f -> f.getAmount() != null)
            .map(TariffSettlementFee::getAmount)
            .map(AmountUtil::roundMoney)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        this.totalAmount = AmountUtil.roundMoney(shipmentAmount.add(feeAmount));
        this.totalFeeAmount = AmountUtil.roundMoney(feeAmount);
    }

    // 规则：结算生效时，收款方必须与付款申请一致
    public void attachToPaymentRequest(PaymentRequest paymentRequest) {
        AssertionUtils.must(this.status == TariffSettlementStatus.EFFECTIVE, "结算单状态不正确");
        AssertionUtils.must(!Boolean.TRUE.equals(this.isPaid), "结算单已付款");
        AssertionUtils.must(this.paymentRequest == null, "结算单已关联其他付款申请");
        AssertionUtils.must(this.payee != null
            && this.payee.getId().equals(paymentRequest.getForwarder().getId()), "收款方不一致");
        AssertionUtils.must(this.currency != null
            && this.currency.equals(paymentRequest.getCurrency()), "币种不一致");
        this.paymentRequest = paymentRequest;
    }

    // 规则：未付款时可解除付款申请关联
    public void detachFromPaymentRequest(PaymentRequest paymentRequest) {
        AssertionUtils.must(this.paymentRequest != null
            && this.paymentRequest.getId().equals(paymentRequest.getId()), "结算单未关联该付款申请");
        AssertionUtils.must(!Boolean.TRUE.equals(this.isPaid), "结算单已付款，无法移除");
        this.paymentRequest = null;
    }

    // 规则：已关联付款申请且状态生效才能标记付款
    public void markPaid() {
        AssertionUtils.must(this.status == TariffSettlementStatus.EFFECTIVE, "结算单状态不正确");
        AssertionUtils.must(!Boolean.TRUE.equals(this.isPaid), "结算单已付款");
        AssertionUtils.must(this.paymentRequest != null, "结算单未关联付款申请");
        this.isPaid = true;
    }

    // 规则：已付款才能撤销付款状态，但不解除付款申请关联
    public void revokePayment() {
        AssertionUtils.must(Boolean.TRUE.equals(this.isPaid), "结算单未付款");
        this.isPaid = false;
    }
}