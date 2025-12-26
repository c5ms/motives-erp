package com.motiveschina.erp.domain.purchasev2;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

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

    @Embedded
    private PurchaseFee purchaseFee = PurchaseFee.empty();

    public void tidy() {
        if (this.quantity == null || this.price == null) {
            this.purchaseFee = PurchaseFee.empty();
            return;
        }
        if (this.purchaseFee == null) {
            this.purchaseFee = PurchaseFee.empty();
        }
        BigDecimal totalAmountWithTax = this.quantity.multiply(this.price)
            .setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        this.purchaseFee.calculateFromTotalAmountWithTax(totalAmountWithTax, null);
    }

    public void calculateFee(BigDecimal taxRate) {
        if (this.quantity == null || this.price == null) {
            this.purchaseFee = PurchaseFee.empty();
            return;
        }
        if (this.purchaseFee == null) {
            this.purchaseFee = PurchaseFee.empty();
        }
        BigDecimal totalAmountWithTax = this.quantity.multiply(this.price);
        this.purchaseFee.calculateFromTotalAmountWithTax(totalAmountWithTax, taxRate);
    }
}

