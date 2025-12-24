package com.motiveschina.erp.domain.plan.delivery;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Embeddable
@Getter
@Setter(AccessLevel.PROTECTED)
@EqualsAndHashCode
public class DeliveryQuantity {

    @Column(name = "demand_qty", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal demandQty = BigDecimal.ZERO;

    @Column(name = "shipped_qty", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal shippedQty = BigDecimal.ZERO;

    @Column(name = "pending_qty", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal pendingQty = BigDecimal.ZERO;

    public static DeliveryQuantity empty() {
        return new DeliveryQuantity();
    }

    public static DeliveryQuantity ofDemand(BigDecimal demandQty) {
        if (demandQty == null || demandQty.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("需求数量不能为负数");
        }
        return of(demandQty, BigDecimal.ZERO, demandQty);
    }

    public static DeliveryQuantity of(BigDecimal demandQty, BigDecimal shippedQty, BigDecimal pendingQty) {
        var quantity = new DeliveryQuantity();
        quantity.setDemandQty(demandQty != null ? demandQty : BigDecimal.ZERO);
        quantity.setShippedQty(shippedQty != null ? shippedQty : BigDecimal.ZERO);
        quantity.setPendingQty(pendingQty != null ? pendingQty : BigDecimal.ZERO);
        return quantity;
    }

    public DeliveryQuantity withShippedQty(BigDecimal newShippedQty) {
        if (newShippedQty == null || newShippedQty.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("已出运量不能为负数");
        }
        var newPendingQty = this.demandQty.subtract(newShippedQty);
        if (newPendingQty.compareTo(BigDecimal.ZERO) < 0) {
            newPendingQty = BigDecimal.ZERO;
        }
        return of(this.demandQty, newShippedQty, newPendingQty);
    }

    public boolean isEmpty() {
        return this.demandQty.compareTo(BigDecimal.ZERO) <= 0;
    }

    public boolean isPendingAny() {
        return this.pendingQty.compareTo(BigDecimal.ZERO) > 0;
    }

    public boolean isPendingAll() {
        return this.shippedQty.compareTo(BigDecimal.ZERO) <= 0
            && this.demandQty.compareTo(BigDecimal.ZERO) > 0;
    }

    public boolean hasShippedAny() {
        return this.shippedQty.compareTo(BigDecimal.ZERO) > 0;
    }

    public boolean hasShippedAll() {
        return this.shippedQty.compareTo(this.demandQty) >= 0;
    }

    public BigDecimal getFulfillmentRate() {
        if (this.demandQty.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        return this.shippedQty
            .divide(this.demandQty, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP)
            .multiply(BigDecimal.valueOf(100));
    }

}

