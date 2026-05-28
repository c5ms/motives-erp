package com.motiveschina.erp.domain.financial.settlement;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.financial.payment.PaymentRequest;
import com.motiveschina.erp.domain.production.schedule.ProductionContract;
import com.motiveschina.erp.domain.production.schedule.ProductionContractFee;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Factory;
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
@Table(name = "production_settlement")
@Getter
@Setter
@FieldNameConstants
public class ProductionSettlement extends AbstractDomainRoot {

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "production_contract_id")
    private ProductionContract productionContract;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "production_factory_id")
    private Factory productionFactory;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_factory_id")
    private Factory paymentFactory;

    @ElementCollection
    @CollectionTable(name = "production_settlement_contract_fee", joinColumns = @JoinColumn(name = "settlement_id"))
    @Column(name = "contract_fee_id")
    private List<Long> contractFeeIds = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "production_settlement_other_fee", joinColumns = @JoinColumn(name = "settlement_id"))
    @Column(name = "other_fee_id")
    private List<Long> otherFeeIds = new ArrayList<>();

    @Column(name = "total_other_fee_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalOtherFeeAmount;

    @Column(name = "paid_other_fee_offset_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal paidOtherFeeOffsetAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private ProductionSettlementStatus status = ProductionSettlementStatus.DRAFT;

    @Column(name = "total_settled_qty")
    private Integer totalSettledQty;

    @Column(name = "shipment_count")
    private Integer shipmentCount = 0;

    @Column(name = "total_settled_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalSettledAmount;

    @Column(name = "total_settlement_fee_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalSettlementFeeAmount;

    @Column(name = "total_shipment_fee_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalShipmentFeeAmount;

    @Column(name = "total_allocated_fee_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAllocatedFeeAmount;

    @Column(name = "total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount;

    @Column(name = "total_contract_fee_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalContractFeeAmount;

    @Column(name = "remark", length = 500)
    private String remark;

    @Column(name = "invoice_remark", length = 500)
    private String invoiceRemark;

    @Column(name = "settlement_date")
    private LocalDate settlementDate;

    @Column(name = "settler", length = 50)
    private String settler;

    @OneToMany(mappedBy = "productionSettlement", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductionSettlementFee> settlementFees = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_request_id")
    private PaymentRequest paymentRequest;

    @Column(name = "is_paid", columnDefinition = "boolean default false")
    private Boolean isPaid = false;

    public static ProductionSettlement create(ProductionContract contract) {
        var settlement = new ProductionSettlement();
        settlement.setProductionContract(contract);
        settlement.setProductionFactory(contract.getProductionFactory());
        settlement.setCustomer(contract.getCustomer());
        settlement.setCompany(contract.getCompany());
        settlement.setPaymentFactory(contract.getPaymentFactory());
        settlement.setStatus(ProductionSettlementStatus.DRAFT);
        settlement.setShipmentCount(0);
        return settlement;
    }

    public void calculateTotalAmount(List<BulkShipment> shipments, List<ProductionContractFee> contractFees) {
        Integer totalQty = 0;
        BigDecimal itemsAmount = BigDecimal.ZERO;
        BigDecimal shipmentFeeAmount = BigDecimal.ZERO;
        BigDecimal allocatedFeeAmount = BigDecimal.ZERO;

        if (CollUtil.isNotEmpty(shipments)) {
            for (var shipment : shipments) {
                if (shipment.getSettledQty() != null) {
                    totalQty += shipment.getSettledQty();
                }
                if (shipment.getSettledAmount() != null) {
                    itemsAmount = itemsAmount.add(shipment.getSettledAmount());
                }
                if (shipment.getTotalFeeAmount() != null) {
                    shipmentFeeAmount = shipmentFeeAmount.add(shipment.getTotalFeeAmount());
                }
                if (shipment.getAllocatedFeeAmount() != null) {
                    allocatedFeeAmount = allocatedFeeAmount.add(shipment.getAllocatedFeeAmount());
                }
            }
        }

        BigDecimal contractFeeAmount = BigDecimal.ZERO;
        if (CollUtil.isNotEmpty(this.contractFeeIds) && CollUtil.isNotEmpty(contractFees)) {
            contractFeeAmount = contractFees.stream()
                .filter(f -> this.contractFeeIds.contains(f.getId()))
                .map(ProductionContractFee::getAmount)
                .filter(Objects::nonNull)
                .map(AmountUtil::roundMoney)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        this.totalSettledQty = totalQty;
        this.totalSettledAmount = itemsAmount;
        this.totalContractFeeAmount = contractFeeAmount;
        this.totalShipmentFeeAmount = shipmentFeeAmount;
        this.totalAllocatedFeeAmount = allocatedFeeAmount;
        this.totalSettlementFeeAmount = NumberUtil.add(shipmentFeeAmount, allocatedFeeAmount);
        this.totalAmount = NumberUtil.add(itemsAmount, contractFeeAmount, shipmentFeeAmount, allocatedFeeAmount);
    }

    public void addSettlementFee(ProductionSettlementFee fee) {
        fee.setProductionSettlement(this);
        this.settlementFees.add(fee);
    }

    public void removeSettlementFee(Long feeId) {
        this.settlementFees.removeIf(fee -> fee.hasTheSameId(feeId));
    }

    public void removeShipmentFees(Long shipmentId) {
        this.settlementFees.removeIf(fee -> fee.getShipment() != null && fee.getShipment().hasTheSameId(shipmentId));
    }

    public boolean canEdit() {
        return this.status == ProductionSettlementStatus.DRAFT
            || this.status == ProductionSettlementStatus.CANCELED;
    }

    public void attachToPaymentRequest(PaymentRequest paymentRequest) {
        AssertionUtils.must(this.status == ProductionSettlementStatus.EFFECTIVE, "结算单状态不正确");
        AssertionUtils.must(!Boolean.TRUE.equals(this.isPaid), "结算单已付款");
        AssertionUtils.must(this.paymentRequest == null, "结算单已关联其他付款申请");
        AssertionUtils.must(this.paymentFactory != null
            && this.paymentFactory.getId().equals(paymentRequest.getFactory().getId()), "收款方不一致");
        AssertionUtils.must(this.productionContract != null && this.productionContract.getPaymentCurrency() != null
            && this.productionContract.getPaymentCurrency().equals(paymentRequest.getCurrency()), "币种不一致");
        this.paymentRequest = paymentRequest;
    }

    public void detachFromPaymentRequest(PaymentRequest paymentRequest) {
        AssertionUtils.must(this.paymentRequest != null
            && this.paymentRequest.getId().equals(paymentRequest.getId()), "结算单未关联该付款申请");
        AssertionUtils.must(!Boolean.TRUE.equals(this.isPaid), "结算单已付款，无法移除");
        this.paymentRequest = null;
    }

    public void markPaid() {
        AssertionUtils.must(this.status == ProductionSettlementStatus.EFFECTIVE, "结算单状态不正确");
        AssertionUtils.must(!Boolean.TRUE.equals(this.isPaid), "结算单已付款");
        AssertionUtils.must(this.paymentRequest != null, "结算单未关联付款申请");
        this.isPaid = true;
    }

    public void revokePayment() {
        AssertionUtils.must(Boolean.TRUE.equals(this.isPaid), "结算单未付款");
        this.paymentRequest = null;
        this.isPaid = false;
    }
}
