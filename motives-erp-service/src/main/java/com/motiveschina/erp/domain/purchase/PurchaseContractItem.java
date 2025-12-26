package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "purchase_contract_item")
@Getter
@Setter
@FieldNameConstants
public class PurchaseContractItem extends AbstractDomainRoot {

    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "采购合同项状态无效");

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_contract_id", nullable = false)
    private PurchaseContract purchaseContract;

    @Column(name = "schedule_id", nullable = false)
    private Long scheduleId;

    @Column(name = "sales_order_id", nullable = false)
    private Long salesOrderId;

    @Column(name = "delivery_date")
    private LocalDate deliveryDate;

    @Column(name = "quantity", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal quantity = BigDecimal.ZERO;

    @Column(name = "price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal price = BigDecimal.ZERO;

    @OneToMany(mappedBy = "purchaseContractItem", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PurchaseContractItemFee> fees = new ArrayList<>();

    @Column(name = "extra_fee_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal extraFeeAmount = BigDecimal.ZERO;

    @Embedded
    private PurchaseContractFee amount = PurchaseContractFee.empty();

    public void calculateFee(BigDecimal taxRate) {
        if (this.quantity == null || this.price == null) {
            this.amount = PurchaseContractFee.empty();
            this.extraFeeAmount = BigDecimal.ZERO;
            return;
        }
        if (this.amount == null) {
            this.amount = PurchaseContractFee.empty();
        }
        BigDecimal baseAmount = this.quantity.multiply(this.price);
        BigDecimal feesAmount = BigDecimal.ZERO;
        if (this.fees != null) {
            feesAmount = this.fees.stream()
                .map(PurchaseContractItemFee::getAmount)
                .filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        }
        this.extraFeeAmount = feesAmount;
        BigDecimal totalAmountWithTax = baseAmount.add(feesAmount);
        this.amount.calculateFromTotalAmountWithTax(totalAmountWithTax, taxRate);
    }
}

